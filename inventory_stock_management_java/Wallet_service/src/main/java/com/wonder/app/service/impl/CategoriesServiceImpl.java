package com.wonder.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wonder.app.domain.Categories;
import com.wonder.app.mapper.CategoriesDao;
import com.wonder.app.request.CategoriesRequest;
import com.wonder.app.service.CategoriesService;
import com.wonder.common.utils.StringUtils;
import com.wonder.framework.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class CategoriesServiceImpl extends ServiceImpl<CategoriesDao, Categories> implements CategoriesService {

    private static final String CATEGORIES_CACHE_KEY = "inv:categories:all";
    private static final long CATEGORIES_TTL_MINUTES = 15L;

    @Autowired
    private RedisCache redisCache;

    @Override
    public IPage<Categories> selectList(CategoriesRequest request, Page<Categories> page) {
        String nameFilter = (request != null && StringUtils.hasText(request.getName()))
                ? request.getName().trim()
                : null;
        boolean hasFilter = (request != null)
                && (request.getId() != null || nameFilter != null);

        if (hasFilter) {
            QueryWrapper<Categories> queryWrapper = new QueryWrapper<>();
            if (request.getId() != null) {
                queryWrapper.eq("id", request.getId());
            }
            if (nameFilter != null) {
                queryWrapper.like("name", nameFilter);
            }
            queryWrapper.orderByDesc("id");
            return this.baseMapper.selectPage(page, queryWrapper);
        }

        List<Categories> allCategories = getOrLoadCachedCategories();

        long pageNum = page.getCurrent() > 0 ? page.getCurrent() : 1L;
        long pageSize = page.getSize() > 0 ? page.getSize() : 10L;
        long total = allCategories.size();

        int fromIndex = (int) Math.min((pageNum - 1) * pageSize, total);
        int toIndex = (int) Math.min(fromIndex + pageSize, total);

        Page<Categories> resultPage = new Page<>(pageNum, pageSize, total);
        if (fromIndex < toIndex) {
            resultPage.setRecords(allCategories.subList(fromIndex, toIndex));
        } else {
            resultPage.setRecords(Collections.emptyList());
        }
        return resultPage;
    }

    private List<Categories> getOrLoadCachedCategories() {
        Object cached = redisCache.get(CATEGORIES_CACHE_KEY);
        if (cached instanceof List<?>) {
            @SuppressWarnings("unchecked")
            List<Categories> list = (List<Categories>) cached;
            return list;
        }

        QueryWrapper<Categories> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id");
        List<Categories> fromDb = this.baseMapper.selectList(queryWrapper);
        redisCache.set(CATEGORIES_CACHE_KEY, fromDb, CATEGORIES_TTL_MINUTES);
        return fromDb;
    }

    @Override
    public String validate(Categories entity, String aNew) {
        return "";
    }

    @Override
    public void evictCategoriesCache() {
        redisCache.evict(CATEGORIES_CACHE_KEY);
    }
}