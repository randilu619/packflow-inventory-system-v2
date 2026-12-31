package com.wonder.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wonder.app.domain.Categories;
import com.wonder.app.request.CategoriesRequest;
import com.wonder.app.service.CategoriesService;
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

@Api(tags = "Categories")
@RestController
@RequestMapping("/app/Categories")
public class CategoriesController {

    @Autowired
    private CategoriesService categoriesService;

    @ApiOperation(value = "Categories List")
    @RequestMapping(value = "/index", method = RequestMethod.POST)
    public Map<String, Object> index(@RequestBody CategoriesRequest categoriesRequest) {
        long pageNum = (categoriesRequest.getPage() > 0)
                ? categoriesRequest.getPage() : 1L;
        long pageSize = (categoriesRequest.getLimit() > 0)
                ? categoriesRequest.getLimit() : 10L;

        Page<Categories> page = new Page<>(pageNum, pageSize);
        IPage<Categories> list = categoriesService.selectList(categoriesRequest, page);

        Map<String, Object> retMap = new HashMap<>();
        retMap.put("data", CommonPage.restPage(list));

        return AjaxMap.success(retMap);
    }

    @PostMapping("/add")
    @ApiOperation(value = "Add Category")
    public AjaxResult<Categories> add(@RequestBody Categories entity) {
        if (null != entity) {
            String validate = categoriesService.validate(entity, "new");
            if (StringUtils.hasText(validate)) {
                return AjaxResult.failed(validate);
            }
            entity.setCreated_at(new Date());
            entity.setUpdated_at(new Date());
            boolean rsg = categoriesService.save(entity);
            if (rsg) {
                categoriesService.evictCategoriesCache();
                return AjaxResult.success("system.success");
            } else {
                return AjaxResult.failed("system.fail");
            }
        } else {
            return AjaxResult.failed("system.parameterError");
        }
    }

    @PostMapping("/update")
    @ApiOperation(value = "Update Category")
    public AjaxResult<Categories> update(@RequestBody Categories entity) {
        if (null != entity) {
            String validate = categoriesService.validate(entity, "update");
            if (StringUtils.hasText(validate)) {
                return AjaxResult.failed(validate);
            }
            entity.setUpdated_at(new Date());

            boolean rsg = categoriesService.updateById(entity);
            if (rsg) {
                categoriesService.evictCategoriesCache();
                return AjaxResult.success("system.success");
            } else {
                return AjaxResult.failed("system.fail");
            }
        } else {
            return AjaxResult.failed("system.parameterError");
        }
    }

    @PostMapping("/delete")
    @ApiOperation(value = "Delete Category")
    public AjaxResult<Categories> delete(@RequestBody Map<String, Object> map) {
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

        boolean rsg = categoriesService.removeBatchByIds(idList);
        if (rsg) {
            categoriesService.evictCategoriesCache();
            return AjaxResult.success("system.success");
        } else {
            return AjaxResult.failed("system.fail");
        }
    }
}