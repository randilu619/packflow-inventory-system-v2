package com.wonder.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wonder.app.domain.StockMovements;
import com.wonder.app.request.StockMovementsRequest;
import com.wonder.app.request.StockTransferRequest;
import com.wonder.app.service.ProductsService;
import com.wonder.app.service.StockMovementsService;
import com.wonder.app.service.impl.ProductsServiceImpl;
import com.wonder.common.common.AjaxMap;
import com.wonder.common.common.AjaxResult;
import com.wonder.common.common.CommonPage;
import com.wonder.common.utils.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "StockMovements")
@RestController
@RequestMapping("/app/StockMovements")
public class StockMovementsController {

    @Autowired
    private StockMovementsService stockMovementsService;

    @Autowired
    private ProductsService productsService;

    @ApiOperation(value = "Stock Movements List")
    @RequestMapping(value = "/index", method = RequestMethod.POST)
    public Map<String, Object> index(@RequestBody StockMovementsRequest stockMovementsRequest) {
        Page<StockMovements> page = new Page<StockMovements>(stockMovementsRequest.getPage(), stockMovementsRequest.getLimit());
        IPage<StockMovements> list = stockMovementsService.selectList(stockMovementsRequest, page);

        Map<String, Object> retMap = new HashMap<>();
        retMap.put("data", CommonPage.restPage(list));

        return AjaxMap.success(retMap);
    }

    /**
     * Add Stock (IN) + update sn_warehouse_stock & sn_stock_movements
     */
    @PostMapping("/addStock")
    @ApiOperation(value = "Add Stock (IN)")
    public AjaxResult<StockMovements> addStock(@RequestBody StockMovements entity) {
        String message = stockMovementsService.addStock(entity);
        if (StringUtils.hasText(message)) {
            return AjaxResult.failed(message);
        }
        return AjaxResult.success("system.success");
    }

    /**
     * Remove Stock (OUT) + prevent negative stock
     */
    @PostMapping("/removeStock")
    @ApiOperation(value = "Remove Stock (OUT)")
    public AjaxResult<StockMovements> removeStock(@RequestBody StockMovements entity) {
        String message = stockMovementsService.removeStock(entity);
        if (StringUtils.hasText(message)) {
            return AjaxResult.failed(message);
        }
        return AjaxResult.success("system.success");
    }

    /**
     * Transfer Stock between warehouses (TRANSFER_OUT + TRANSFER_IN)
     */
    @PostMapping("/transfer")
    @ApiOperation(value = "Transfer Stock Between Warehouses")
    public AjaxResult<StockMovements> transfer(@RequestBody StockTransferRequest request) {
        String message = stockMovementsService.transferStock(request);
        if (StringUtils.hasText(message)) {
            return AjaxResult.failed(message);
        }
        return AjaxResult.success("system.success");
    }

    /**
     * Add Stock Movement (raw log entry)
     */
    @PostMapping("/add")
    @ApiOperation(value = "Add Stock Movement")
    public AjaxResult<StockMovements> add(@RequestBody StockMovements entity) {
        if (null != entity) {
            String validate = stockMovementsService.validate(entity, "new");
            if (StringUtils.hasText(validate)) {
                return AjaxResult.failed(validate);
            }
            entity.setCreated_at(new Date());
            boolean rsg = stockMovementsService.save(entity);
            if (rsg) {
                evictProductCacheSafe(entity.getProduct_id());
                return AjaxResult.success("system.success");
            } else {
                return AjaxResult.failed("system.fail");
            }
        } else {
            return AjaxResult.failed("system.parameterError");
        }
    }

    /**
     * Update Stock Movement
     */
    @PostMapping("/update")
    @ApiOperation(value = "Update Stock Movement")
    public AjaxResult<StockMovements> update(@RequestBody StockMovements entity) {
        if (null != entity) {
            String validate = stockMovementsService.validate(entity, "update");
            if (StringUtils.hasText(validate)) {
                return AjaxResult.failed(validate);
            }
            boolean rsg = stockMovementsService.updateById(entity);
            if (rsg) {
                Long productId = entity.getProduct_id();
                if (productId == null && entity.getId() != null) {
                    StockMovements existing = stockMovementsService.getById(entity.getId());
                    if (existing != null) {
                        productId = existing.getProduct_id();
                    }
                }
                evictProductCacheSafe(productId);
                return AjaxResult.success("system.success");
            } else {
                return AjaxResult.failed("system.fail");
            }
        } else {
            return AjaxResult.failed("system.parameterError");
        }
    }

    /**
     * Delete Stock Movement (Single or Multiple IDs)
     */
    @PostMapping("/delete")
    @ApiOperation(value = "Delete Stock Movement")
    public AjaxResult<StockMovements> delete(@RequestBody Map<String, Object> map) {
        if (map == null || map.get("id") == null) {
            return AjaxResult.failed("system.parameterError");
        }
        String ids = map.get("id").toString();
        ids = StringUtils.remove(ids, '[');
        ids = StringUtils.remove(ids, ']');
        String[] deleteIds = StringUtils.split(ids, ',');
        List<Long> idList = new ArrayList<>();
        for (int i = 0; i < deleteIds.length; i++) {
            idList.add(Long.parseLong(deleteIds[i].trim()));
        }

        List<StockMovements> existingRows = stockMovementsService.listByIds(idList);
        boolean rsg = stockMovementsService.removeBatchByIds(idList);
        if (rsg) {
            if (existingRows != null) {
                for (StockMovements row : existingRows) {
                    evictProductCacheSafe(row.getProduct_id());
                }
            }
            return AjaxResult.success("system.success");
        } else {
            return AjaxResult.failed("system.fail");
        }
    }

    private void evictProductCacheSafe(Long productId) {
        if (productId != null && productsService instanceof ProductsServiceImpl) {
            ((ProductsServiceImpl) productsService).evictProductCache(productId);
        }
    }
}