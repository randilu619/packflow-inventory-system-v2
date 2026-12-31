package com.wonder.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wonder.app.domain.Products;
import com.wonder.app.mapper.ProductsDao;
import com.wonder.app.request.ProductsRequest;
import com.wonder.app.service.ProductsService;
import com.wonder.common.utils.StringUtils;
import com.wonder.framework.redis.RedisCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ProductsServiceImpl extends ServiceImpl<ProductsDao, Products> implements ProductsService {

    private static final Logger log = LoggerFactory.getLogger(ProductsServiceImpl.class);

    private static final String PRODUCTS_LIST_CACHE_KEY = "inv:products:all:v2";
    private static final long PRODUCTS_LIST_TTL_MINUTES = 15L;
    private static final long PRODUCT_TTL_MINUTES = 10L;

    @Autowired
    private RedisCache redisCache;

    private String productKey(Long id) {
        return "inv:product:v2:" + id;
    }

    @Override
    public IPage<Products> selectList(ProductsRequest request, Page<Products> page) {
        String nameFilter = (request != null && StringUtils.hasText(request.getName()))
                ? request.getName().trim()
                : null;
        String skuFilter = (request != null && StringUtils.hasText(request.getSku()))
                ? request.getSku().trim()
                : null;
        Long categoryFilter = (request != null && request.getCategory_id() != null && request.getCategory_id() > 0)
                ? request.getCategory_id()
                : null;
        Long idFilter = (request != null && request.getId() != null && request.getId() > 0)
                ? request.getId()
                : null;

        boolean hasFilter = (idFilter != null
                || nameFilter != null
                || skuFilter != null
                || categoryFilter != null);

        if (hasFilter) {
            QueryWrapper<Products> queryWrapper = new QueryWrapper<>();

            if (idFilter != null) {
                queryWrapper.eq("id", idFilter);
            }
            if (categoryFilter != null) {
                queryWrapper.eq("category_id", categoryFilter);
            }
            if (nameFilter != null && skuFilter != null && nameFilter.equalsIgnoreCase(skuFilter)) {
                queryWrapper.and(w -> w.like("name", nameFilter).or().like("sku", skuFilter));
            } else {
                if (nameFilter != null) {
                    queryWrapper.like("name", nameFilter);
                }
                if (skuFilter != null) {
                    queryWrapper.like("sku", skuFilter);
                }
            }

            queryWrapper.orderByDesc("id");
            return this.baseMapper.selectPage(page, queryWrapper);
        }

        List<Products> allProducts = getOrLoadCachedProducts();

        long pageNum = page.getCurrent() > 0 ? page.getCurrent() : 1L;
        long pageSize = page.getSize() > 0 ? page.getSize() : 10L;
        long total = allProducts.size();

        int fromIndex = (int) Math.min((pageNum - 1) * pageSize, total);
        int toIndex = (int) Math.min(fromIndex + pageSize, total);

        Page<Products> resultPage = new Page<>(pageNum, pageSize, total);
        if (fromIndex < toIndex) {
            resultPage.setRecords(new ArrayList<>(allProducts.subList(fromIndex, toIndex)));
        } else {
            resultPage.setRecords(Collections.emptyList());
        }
        return resultPage;
    }

    private List<Products> getOrLoadCachedProducts() {
        try {
            Object cached = redisCache.get(PRODUCTS_LIST_CACHE_KEY);
            if (cached instanceof List<?>) {
                @SuppressWarnings("unchecked")
                List<Products> list = (List<Products>) cached;
                log.info("Redis CACHE HIT for {}", PRODUCTS_LIST_CACHE_KEY);
                return new ArrayList<>(list);
            }
        } catch (Exception ex) {
            log.warn("Redis read failed for {}, falling back to MySQL: {}", PRODUCTS_LIST_CACHE_KEY, ex.getMessage());
        }

        QueryWrapper<Products> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id");
        List<Products> fromDb = this.baseMapper.selectList(queryWrapper);

        try {
            redisCache.set(PRODUCTS_LIST_CACHE_KEY, new ArrayList<>(fromDb), PRODUCTS_LIST_TTL_MINUTES);
            log.info("Redis CACHE SET for {} ({} products, TTL {} mins)", PRODUCTS_LIST_CACHE_KEY, fromDb.size(), PRODUCTS_LIST_TTL_MINUTES);
        } catch (Exception ex) {
            log.warn("Redis write failed for {}: {}", PRODUCTS_LIST_CACHE_KEY, ex.getMessage());
        }

        return fromDb;
    }

    @Override
    public String validate(Products entity, String aNew) {
        if (entity == null) {
            return "Product data cannot be empty";
        }
        if (!StringUtils.hasText(entity.getName())) {
            return "Product name is required";
        }
        if (!StringUtils.hasText(entity.getSku())) {
            return "SKU is required";
        }

        QueryWrapper<Products> skuWrapper = new QueryWrapper<>();
        skuWrapper.eq("sku", entity.getSku().trim());

        if (!"new".equals(aNew) && entity.getId() != null) {
            skuWrapper.ne("id", entity.getId());
        }

        if (this.count(skuWrapper) > 0) {
            return "Duplicate SKU: '" + entity.getSku() + "' already exists";
        }

        return "";
    }

    @Override
    public Products getCachedProductById(Long id) {
        if (id == null) {
            return null;
        }
        String key = productKey(id);
        try {
            Object cached = redisCache.get(key);
            if (cached instanceof Products) {
                return (Products) cached;
            }
        } catch (Exception ex) {
            log.warn("Redis read failed for {}, falling back to MySQL: {}", key, ex.getMessage());
        }

        Products fromDb = this.getById(id);
        if (fromDb != null) {
            try {
                redisCache.set(key, fromDb, PRODUCT_TTL_MINUTES);
            } catch (Exception ex) {
                log.warn("Redis write failed for {}: {}", key, ex.getMessage());
            }
        }
        return fromDb;
    }

    @Override
    public void evictProductCache(Long id) {
        if (id != null) {
            redisCache.evict(productKey(id));
        }
    }

    @Override
    public void evictProductsListCache() {
        redisCache.evict(PRODUCTS_LIST_CACHE_KEY);
    }
}