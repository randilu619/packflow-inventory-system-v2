package com.wonder.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wonder.app.domain.StockMovements;
import com.wonder.app.domain.WarehouseStock;
import com.wonder.app.mapper.StockMovementsDao;
import com.wonder.app.request.StockMovementsRequest;
import com.wonder.app.request.StockTransferRequest;
import com.wonder.app.service.ProductsService;
import com.wonder.app.service.StockMovementsService;
import com.wonder.app.service.WarehouseStockService;
import com.wonder.app.service.WarehousesService;
import com.wonder.common.utils.StringUtils;
import com.wonder.framework.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
public class StockMovementsImpl extends ServiceImpl<StockMovementsDao, StockMovements> implements StockMovementsService {

    private static final long LOCK_TTL_SECONDS = 10L;

    @Autowired
    private WarehouseStockService warehouseStockService;

    @Autowired
    private ProductsService productsService;

    @Autowired
    private WarehousesService warehousesService;

    @Autowired
    private RedisCache redisCache;

    private static final List<String> ALLOWED_MOVEMENT_TYPES = Arrays.asList(
            "IN", "OUT", "ADJUSTMENT", "TRANSFER_IN", "TRANSFER_OUT"
    );

    @Override
    public IPage<StockMovements> selectList(StockMovementsRequest request, Page<StockMovements> page) {
        QueryWrapper<StockMovements> queryWrapper = new QueryWrapper<>();
        if (request != null) {
            if (null != request.getId()) {
                queryWrapper.eq("id", request.getId());
            }
            if (null != request.getProduct_id()) {
                queryWrapper.eq("product_id", request.getProduct_id());
            }
            if (null != request.getWarehouse_id()) {
                queryWrapper.eq("warehouse_id", request.getWarehouse_id());
            }
            if (StringUtils.hasText(request.getMovement_type())) {
                queryWrapper.eq("movement_type", request.getMovement_type().trim());
            }
            if (StringUtils.hasText(request.getReference_code())) {
                String kw = request.getReference_code().trim();
                queryWrapper.and(w -> w.like("reference_code", kw)
                        .or().like("note", kw));
            }
        }

        queryWrapper.orderByDesc("id");
        return this.baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    public String validate(StockMovements entity, String aNew) {
        if (entity == null) {
            return "Stock movement data cannot be empty";
        }
        if (entity.getProduct_id() == null) {
            return "Product ID is required";
        }
        if (entity.getWarehouse_id() == null) {
            return "Warehouse ID is required";
        }
        if (!StringUtils.hasText(entity.getMovement_type()) || !ALLOWED_MOVEMENT_TYPES.contains(entity.getMovement_type())) {
            return "Invalid movement type. Allowed: IN, OUT, ADJUSTMENT, TRANSFER_IN, TRANSFER_OUT";
        }
        if (entity.getQuantity_delta() == null || entity.getQuantity_delta().compareTo(BigDecimal.ZERO) == 0) {
            return "Quantity delta cannot be empty or zero";
        }
        return "";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String addStock(StockMovements entity) {
        if (entity == null || entity.getProduct_id() == null || entity.getWarehouse_id() == null) {
            return "Product ID and Warehouse ID are required";
        }
        if (entity.getQuantity_delta() == null || entity.getQuantity_delta().compareTo(BigDecimal.ZERO) <= 0) {
            return "Quantity must be greater than 0";
        }
        if (productsService.getById(entity.getProduct_id()) == null) {
            return "Product not found";
        }
        if (warehousesService.getById(entity.getWarehouse_id()) == null) {
            return "Warehouse not found";
        }

        String lockKey = "lock:stock:p:" + entity.getProduct_id() + ":w:" + entity.getWarehouse_id();
        String lockToken = redisCache.acquireLock(lockKey, LOCK_TTL_SECONDS);
        if (lockToken == null) {
            return "Another stock operation is in progress for this product and warehouse. Please retry.";
        }

        try {
            BigDecimal addQty = entity.getQuantity_delta();

            StockMovements movement = new StockMovements();
            movement.setProduct_id(entity.getProduct_id());
            movement.setWarehouse_id(entity.getWarehouse_id());
            movement.setMovement_type("IN");
            movement.setQuantity_delta(addQty);
            movement.setReference_code(entity.getReference_code());
            movement.setNote(entity.getNote());
            movement.setCreated_at(new Date());
            this.save(movement);

            WarehouseStock stock = getWarehouseStockRecord(entity.getProduct_id(), entity.getWarehouse_id());
            if (stock == null) {
                stock = new WarehouseStock();
                stock.setProduct_id(entity.getProduct_id());
                stock.setWarehouse_id(entity.getWarehouse_id());
                stock.setQuantity(addQty);
                warehouseStockService.save(stock);
            } else {
                stock.setQuantity(stock.getQuantity().add(addQty));
                warehouseStockService.updateById(stock);
            }

            evictProductCacheSafe(entity.getProduct_id());
            return "";
        } finally {
            redisCache.releaseLock(lockKey, lockToken);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String removeStock(StockMovements entity) {
        if (entity == null || entity.getProduct_id() == null || entity.getWarehouse_id() == null) {
            return "Product ID and Warehouse ID are required";
        }
        if (entity.getQuantity_delta() == null || entity.getQuantity_delta().compareTo(BigDecimal.ZERO) <= 0) {
            return "Quantity to remove must be greater than 0";
        }

        String lockKey = "lock:stock:p:" + entity.getProduct_id() + ":w:" + entity.getWarehouse_id();
        String lockToken = redisCache.acquireLock(lockKey, LOCK_TTL_SECONDS);
        if (lockToken == null) {
            return "Another stock operation is in progress for this product and warehouse. Please retry.";
        }

        try {
            BigDecimal removeQty = entity.getQuantity_delta();

            WarehouseStock stock = getWarehouseStockRecord(entity.getProduct_id(), entity.getWarehouse_id());
            if (stock == null || stock.getQuantity().compareTo(removeQty) < 0) {
                BigDecimal available = (stock == null) ? BigDecimal.ZERO : stock.getQuantity();
                return "Insufficient stock! Available: " + available + ", Requested: " + removeQty;
            }

            stock.setQuantity(stock.getQuantity().subtract(removeQty));
            warehouseStockService.updateById(stock);

            StockMovements movement = new StockMovements();
            movement.setProduct_id(entity.getProduct_id());
            movement.setWarehouse_id(entity.getWarehouse_id());
            movement.setMovement_type("OUT");
            movement.setQuantity_delta(removeQty.negate());
            movement.setReference_code(entity.getReference_code());
            movement.setNote(entity.getNote());
            movement.setCreated_at(new Date());
            this.save(movement);

            evictProductCacheSafe(entity.getProduct_id());
            return "";
        } finally {
            redisCache.releaseLock(lockKey, lockToken);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String transferStock(StockTransferRequest request) {
        if (request == null || request.getProduct_id() == null
                || request.getFrom_warehouse_id() == null || request.getTo_warehouse_id() == null) {
            return "Product ID, From Warehouse ID, and To Warehouse ID are required";
        }
        if (request.getFrom_warehouse_id().equals(request.getTo_warehouse_id())) {
            return "Source and Destination warehouses cannot be the same";
        }
        if (request.getQuantity() == null || request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            return "Transfer quantity must be greater than 0";
        }
        if (productsService.getById(request.getProduct_id()) == null) {
            return "Product not found";
        }
        if (warehousesService.getById(request.getFrom_warehouse_id()) == null
                || warehousesService.getById(request.getTo_warehouse_id()) == null) {
            return "One or both warehouses not found";
        }

        Long firstWarehouseId = Math.min(request.getFrom_warehouse_id(), request.getTo_warehouse_id());
        Long secondWarehouseId = Math.max(request.getFrom_warehouse_id(), request.getTo_warehouse_id());

        String firstLockKey = "lock:stock:p:" + request.getProduct_id() + ":w:" + firstWarehouseId;
        String secondLockKey = "lock:stock:p:" + request.getProduct_id() + ":w:" + secondWarehouseId;

        String firstToken = redisCache.acquireLock(firstLockKey, LOCK_TTL_SECONDS);
        if (firstToken == null) {
            return "Another stock operation is in progress. Please retry.";
        }

        String secondToken = redisCache.acquireLock(secondLockKey, LOCK_TTL_SECONDS);
        if (secondToken == null) {
            redisCache.releaseLock(firstLockKey, firstToken);
            return "Another stock operation is in progress for the target warehouse. Please retry.";
        }

        try {
            BigDecimal qty = request.getQuantity();

            WarehouseStock sourceStock = getWarehouseStockRecord(request.getProduct_id(), request.getFrom_warehouse_id());
            if (sourceStock == null || sourceStock.getQuantity().compareTo(qty) < 0) {
                BigDecimal available = (sourceStock == null) ? BigDecimal.ZERO : sourceStock.getQuantity();
                return "Insufficient stock in source warehouse! Available: " + available;
            }
            sourceStock.setQuantity(sourceStock.getQuantity().subtract(qty));
            warehouseStockService.updateById(sourceStock);

            StockMovements outMovement = new StockMovements();
            outMovement.setProduct_id(request.getProduct_id());
            outMovement.setWarehouse_id(request.getFrom_warehouse_id());
            outMovement.setMovement_type("TRANSFER_OUT");
            outMovement.setQuantity_delta(qty.negate());
            outMovement.setReference_code(request.getReference_code());
            outMovement.setNote(request.getNote());
            outMovement.setCreated_at(new Date());
            this.save(outMovement);

            WarehouseStock destStock = getWarehouseStockRecord(request.getProduct_id(), request.getTo_warehouse_id());
            if (destStock == null) {
                destStock = new WarehouseStock();
                destStock.setProduct_id(request.getProduct_id());
                destStock.setWarehouse_id(request.getTo_warehouse_id());
                destStock.setQuantity(qty);
                warehouseStockService.save(destStock);
            } else {
                destStock.setQuantity(destStock.getQuantity().add(qty));
                warehouseStockService.updateById(destStock);
            }

            StockMovements inMovement = new StockMovements();
            inMovement.setProduct_id(request.getProduct_id());
            inMovement.setWarehouse_id(request.getTo_warehouse_id());
            inMovement.setMovement_type("TRANSFER_IN");
            inMovement.setQuantity_delta(qty);
            inMovement.setReference_code(request.getReference_code());
            inMovement.setNote(request.getNote());
            inMovement.setCreated_at(new Date());
            this.save(inMovement);

            evictProductCacheSafe(request.getProduct_id());
            return "";
        } finally {
            redisCache.releaseLock(secondLockKey, secondToken);
            redisCache.releaseLock(firstLockKey, firstToken);
        }
    }

    private void evictProductCacheSafe(Long productId) {
        if (productsService instanceof ProductsServiceImpl) {
            ((ProductsServiceImpl) productsService).evictProductCache(productId);
        }
    }

    private WarehouseStock getWarehouseStockRecord(Long productId, Long warehouseId) {
        LambdaQueryWrapper<WarehouseStock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WarehouseStock::getProduct_id, productId)
                .eq(WarehouseStock::getWarehouse_id, warehouseId);
        return warehouseStockService.getOne(wrapper);
    }
}