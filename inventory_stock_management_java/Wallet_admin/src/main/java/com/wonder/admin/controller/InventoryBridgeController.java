package com.wonder.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wonder.app.domain.Products;
import com.wonder.app.request.ProductsRequest;
import com.wonder.app.service.CategoriesService;
import com.wonder.app.service.ProductsService;
import com.wonder.app.service.StockMovementsService;
import com.wonder.app.service.WarehouseStockService;
import com.wonder.app.service.WarehousesService;
import com.wonder.common.common.AjaxMap;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "Inventory Bridge")
@RestController
@RequestMapping("/app/Inventory")
public class InventoryBridgeController {

    @Autowired
    private CategoriesService categoriesService;

    @Autowired
    private ProductsService productsService;

    @Autowired
    private WarehousesService warehousesService;

    @Autowired
    private WarehouseStockService warehouseStockService;

    @Autowired
    private StockMovementsService stockMovementsService;

    @PostMapping("/index")
    @ApiOperation(value = "Single Aggregated Inventory Index")
    public Map<String, Object> index(@RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("categories", safeSelectAll(categoriesService.getBaseMapper()));
        payload.put("products", safeSelectCachedProducts());
        payload.put("warehouses", safeSelectAll(warehousesService.getBaseMapper()));
        payload.put("warehouseStock", safeSelectAll(warehouseStockService.getBaseMapper()));
        payload.put("stockMovements", safeSelectAll(stockMovementsService.getBaseMapper()));

        Map<String, Object> retMap = new HashMap<>();
        retMap.put("data", payload);
        return AjaxMap.success(retMap);
    }

    private List<Products> safeSelectCachedProducts() {
        try {
            List<Products> list = productsService
                    .selectList(new ProductsRequest(), new Page<>(1L, 100000L))
                    .getRecords();
            return (list != null) ? new ArrayList<>(list) : new ArrayList<>();
        } catch (Exception e) {
            return safeSelectAll(productsService.getBaseMapper());
        }
    }

    private <T> List<T> safeSelectAll(com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper) {
        try {
            QueryWrapper<T> qw = new QueryWrapper<>();
            qw.orderByDesc("id");
            List<T> list = mapper.selectList(qw);
            return (list != null) ? new ArrayList<>(list) : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}