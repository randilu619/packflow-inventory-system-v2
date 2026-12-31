package com.wonder.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wonder.app.domain.Products;
import com.wonder.app.request.ProductsRequest;

public interface ProductsService extends IService<Products> {

    IPage<Products> selectList(ProductsRequest request, Page<Products> page);

    String validate(Products entity, String aNew);

    Products getCachedProductById(Long id);

    void evictProductCache(Long id);

    void evictProductsListCache();
}