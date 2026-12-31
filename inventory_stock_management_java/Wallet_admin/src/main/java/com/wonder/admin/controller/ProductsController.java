package com.wonder.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wonder.app.domain.Products;
import com.wonder.app.request.ProductsRequest;
import com.wonder.app.service.ProductsService;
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

@Api(tags = "Products")
@RestController
@RequestMapping("/app/Products")
public class ProductsController {

    @Autowired
    private ProductsService productsService;

    @ApiOperation(value = "Products List")
    @RequestMapping(value = "/index", method = RequestMethod.POST)
    public Map<String, Object> index(@RequestBody ProductsRequest productsRequest) {
        long pageNum = (productsRequest != null && productsRequest.getPage() > 0)
                ? productsRequest.getPage() : 1L;
        long pageSize = (productsRequest != null && productsRequest.getLimit() > 0)
                ? productsRequest.getLimit() : 10L;

        Page<Products> page = new Page<>(pageNum, pageSize);
        IPage<Products> list = productsService.selectList(productsRequest, page);

        Map<String, Object> retMap = new HashMap<>();
        retMap.put("data", CommonPage.restPage(list));

        return AjaxMap.success(retMap);
    }

    @PostMapping("/detail")
    @ApiOperation(value = "Cached Product Detail by ID")
    public AjaxResult<Products> detail(@RequestBody Map<String, Object> map) {
        if (map == null || map.get("id") == null) {
            return AjaxResult.failed("Product ID is required");
        }
        Long id;
        try {
            id = Long.parseLong(map.get("id").toString().trim());
        } catch (NumberFormatException ex) {
            return AjaxResult.failed("Invalid Product ID");
        }

        Products product = productsService.getCachedProductById(id);
        if (product == null) {
            return AjaxResult.failed("Product not found");
        }
        return AjaxResult.success(product);
    }

    @PostMapping("/add")
    @ApiOperation(value = "Add Product")
    public AjaxResult<Products> add(@RequestBody Products entity) {
        if (null != entity) {
            String validate = productsService.validate(entity, "new");
            if (StringUtils.hasText(validate)) {
                return AjaxResult.failed(validate);
            }
            entity.setCreated_at(new Date());
            entity.setUpdated_at(new Date());
            boolean rsg = productsService.save(entity);
            if (rsg) {
                productsService.evictProductsListCache();
                return AjaxResult.success("system.success");
            } else {
                return AjaxResult.failed("system.fail");
            }
        } else {
            return AjaxResult.failed("system.parameterError");
        }
    }

    @PostMapping("/update")
    @ApiOperation(value = "Update Product")
    public AjaxResult<Products> update(@RequestBody Products entity) {
        if (null != entity) {
            String validate = productsService.validate(entity, "update");
            if (StringUtils.hasText(validate)) {
                return AjaxResult.failed(validate);
            }
            entity.setUpdated_at(new Date());
            boolean rsg = productsService.updateById(entity);
            if (rsg) {
                productsService.evictProductCache(entity.getId());
                productsService.evictProductsListCache();
                return AjaxResult.success("system.success");
            } else {
                return AjaxResult.failed("system.fail");
            }
        } else {
            return AjaxResult.failed("system.parameterError");
        }
    }

    @PostMapping("/delete")
    @ApiOperation(value = "Delete Product")
    public AjaxResult<Products> delete(@RequestBody Map<String, Object> map) {
        if (map == null || map.get("id") == null) {
            return AjaxResult.failed("system.parameterError");
        }
        String ids = map.get("id").toString().trim();
        ids = StringUtils.remove(ids, '[');
        ids = StringUtils.remove(ids, ']');
        if (!StringUtils.hasText(ids)) {
            return AjaxResult.failed("system.parameterError");
        }

        String[] deleteIds = StringUtils.split(ids, ',');
        List<Long> idList = new ArrayList<>();
        try {
            for (String rawId : deleteIds) {
                if (StringUtils.hasText(rawId)) {
                    idList.add(Long.parseLong(rawId.trim()));
                }
            }
        } catch (NumberFormatException ex) {
            return AjaxResult.failed("system.parameterError");
        }

        if (idList.isEmpty()) {
            return AjaxResult.failed("system.parameterError");
        }

        boolean rsg = productsService.removeBatchByIds(idList);
        if (rsg) {
            for (Long id : idList) {
                productsService.evictProductCache(id);
            }
            productsService.evictProductsListCache();
            return AjaxResult.success("system.success");
        } else {
            return AjaxResult.failed("system.fail");
        }
    }
}