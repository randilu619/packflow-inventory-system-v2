package com.wonder.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wonder.app.domain.WarehouseStock;
import com.wonder.app.request.WarehouseStockRequest;
import com.wonder.app.service.ProductsService;
import com.wonder.app.service.WarehouseStockService;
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

import java.math.BigDecimal;
import java.util.*;

@Api(tags = "WarehouseStock")
@RestController
@RequestMapping("/app/WarehouseStock")
public class WarehouseStockController {

    @Autowired
    private WarehouseStockService warehouseStockService;

    @Autowired
    private ProductsService productsService;

    @ApiOperation(value = "Warehouse Stock List")
    @RequestMapping(value = "/index", method = RequestMethod.POST)
    public Map<String, Object> index(@RequestBody WarehouseStockRequest warehouseStockRequest) {
        Page<WarehouseStock> page = new Page<WarehouseStock>(warehouseStockRequest.getPage(), warehouseStockRequest.getLimit());
        IPage<WarehouseStock> list = warehouseStockService.selectList(warehouseStockRequest, page);

        Map<String, Object> retMap = new HashMap<>();
        retMap.put("data", CommonPage.restPage(list));

        return AjaxMap.success(retMap);
    }

    @PostMapping("/add")
    @ApiOperation(value = "Add Warehouse Stock")
    public AjaxResult<WarehouseStock> add(@RequestBody WarehouseStock entity) {
        if (null != entity) {
            String validate = warehouseStockService.validate(entity, "new");
            if (StringUtils.hasText(validate)) {
                return AjaxResult.failed(validate);
            }
            if (entity.getReserved_quantity() == null) {
                entity.setReserved_quantity(BigDecimal.ZERO);
            }
            if (entity.getVersion() == null) {
                entity.setVersion(0L);
            }
            entity.setUpdated_at(new Date());
            boolean rsg = warehouseStockService.save(entity);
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

    @PostMapping("/update")
    @ApiOperation(value = "Update Warehouse Stock")
    public AjaxResult<WarehouseStock> update(@RequestBody WarehouseStock entity) {
        if (null != entity) {
            String validate = warehouseStockService.validate(entity, "update");
            if (StringUtils.hasText(validate)) {
                return AjaxResult.failed(validate);
            }
            entity.setUpdated_at(new Date());

            boolean rsg = warehouseStockService.updateById(entity);
            if (rsg) {
                Long productId = entity.getProduct_id();
                if (productId == null && entity.getId() != null) {
                    WarehouseStock existing = warehouseStockService.getById(entity.getId());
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

    @PostMapping("/delete")
    @ApiOperation(value = "Delete Warehouse Stock")
    public AjaxResult<WarehouseStock> delete(@RequestBody Map<String, Object> map) {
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

        List<WarehouseStock> existingRows = warehouseStockService.listByIds(idList);
        boolean rsg = warehouseStockService.removeBatchByIds(idList);
        if (rsg) {
            if (existingRows != null) {
                for (WarehouseStock row : existingRows) {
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