package com.wonder.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wonder.app.domain.Warehouses;
import com.wonder.app.request.WarehousesRequest;
import com.wonder.app.service.WarehousesService;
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

import java.util.*;

@Api(tags = "Warehouses")
@RestController
@RequestMapping("/app/Warehouses")
public class WarehousesController {

    @Autowired
    private WarehousesService warehousesService;

    @ApiOperation(value = "Warehouses List")
    @RequestMapping(value = "/index", method = RequestMethod.POST)
    public Map<String, Object> index(@RequestBody WarehousesRequest warehousesRequest) {
        long pageNum = (warehousesRequest != null && warehousesRequest.getPage() > 0)
                ? warehousesRequest.getPage() : 1L;
        long pageSize = (warehousesRequest != null && warehousesRequest.getLimit() > 0)
                ? warehousesRequest.getLimit() : 10L;

        Page<Warehouses> page = new Page<>(pageNum, pageSize);
        IPage<Warehouses> list = warehousesService.selectList(warehousesRequest, page);

        Map<String, Object> retMap = new HashMap<>();
        retMap.put("data", CommonPage.restPage(list));

        return AjaxMap.success(retMap);
    }

    /**
     * Add Warehouse
     */
    @PostMapping("/add")
    @ApiOperation(value = "Add Warehouse")
    public AjaxResult<Warehouses> add(@RequestBody Warehouses entity) {
        if (null != entity) {
            String validate = warehousesService.validate(entity, "new");
            if (StringUtils.hasText(validate)) {
                return AjaxResult.failed(validate);
            }
            entity.setCreated_at(new Date());
            entity.setUpdated_at(new Date());
            boolean rsg = warehousesService.save(entity);
            if (rsg) {
                warehousesService.evictWarehousesCache();
                return AjaxResult.success("system.success");
            } else {
                return AjaxResult.failed("system.fail");
            }
        } else {
            return AjaxResult.failed("system.parameterError");
        }
    }

    /**
     * Update Warehouse
     */
    @PostMapping("/update")
    @ApiOperation(value = "Update Warehouse")
    public AjaxResult<Warehouses> update(@RequestBody Warehouses entity) {
        if (null != entity) {
            String validate = warehousesService.validate(entity, "update");
            if (StringUtils.hasText(validate)) {
                return AjaxResult.failed(validate);
            }
            entity.setUpdated_at(new Date());

            boolean rsg = warehousesService.updateById(entity);
            if (rsg) {
                warehousesService.evictWarehousesCache();
                return AjaxResult.success("system.success");
            } else {
                return AjaxResult.failed("system.fail");
            }
        } else {
            return AjaxResult.failed("system.parameterError");
        }
    }

    /**
     * Delete Warehouse (Single or Multiple IDs)
     */
    @PostMapping("/delete")
    @ApiOperation(value = "Delete Warehouse")
    public AjaxResult<Warehouses> delete(@RequestBody Map<String, Object> map) {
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

        boolean rsg = warehousesService.removeBatchByIds(idList);
        if (rsg) {
            warehousesService.evictWarehousesCache();
            return AjaxResult.success("system.success");
        } else {
            return AjaxResult.failed("system.fail");
        }
    }
}