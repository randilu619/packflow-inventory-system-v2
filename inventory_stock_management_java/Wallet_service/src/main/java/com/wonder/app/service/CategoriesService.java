package com.wonder.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wonder.app.domain.Categories;
import com.wonder.app.request.CategoriesRequest;

public interface CategoriesService extends IService<Categories> {

    IPage<Categories> selectList(CategoriesRequest request, Page<Categories> page);

    String validate(Categories entity, String aNew);

    void evictCategoriesCache();
}