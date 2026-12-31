package com.wonder.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wonder.app.domain.Warehouses;
import com.wonder.app.mapper.WarehousesDao;
import com.wonder.app.request.WarehousesRequest;
import com.wonder.app.service.WarehousesService;
import com.wonder.common.utils.StringUtils;
import com.wonder.framework.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class WarehousesServiceImpl extends ServiceImpl<WarehousesDao, Warehouses> implements WarehousesService {

    private static final String WAREHOUSES_CACHE_KEY = "inv:warehouses:all:v3";
    private static final long WAREHOUSES_TTL_MINUTES = 15L;

    @Autowired
    private RedisCache redisCache;

    @Override
    public IPage<Warehouses> selectList(WarehousesRequest request, Page<Warehouses> page) {
        String nameFilter = (request != null && StringUtils.hasText(request.getName()))
                ? request.getName().trim()
                : null;
        String codeFilter = (request != null && StringUtils.hasText(request.getCode()))
                ? request.getCode().trim()
                : null;

        boolean hasFilter = (request != null)
                && (request.getId() != null
                || nameFilter != null
                || codeFilter != null);

        if (hasFilter) {
            QueryWrapper<Warehouses> queryWrapper = new QueryWrapper<>();

            if (request.getId() != null) {
                queryWrapper.eq("id", request.getId());
            }

            if (nameFilter != null && codeFilter != null && nameFilter.equalsIgnoreCase(codeFilter)) {
                queryWrapper.and(w -> w.like("name", nameFilter).or().like("code", codeFilter));
            } else {
                if (nameFilter != null) {
                    queryWrapper.like("name", nameFilter);
                }
                if (codeFilter != null) {
                    queryWrapper.like("code", codeFilter);
                }
            }

            queryWrapper.orderByDesc("id");
            return this.baseMapper.selectPage(page, queryWrapper);
        }

        List<Warehouses> allWarehouses = getOrLoadCachedWarehouses();

        long pageNum = page.getCurrent() > 0 ? page.getCurrent() : 1L;
        long pageSize = page.getSize() > 0 ? page.getSize() : 10L;
        long total = allWarehouses.size();

        int fromIndex = (int) Math.min((pageNum - 1) * pageSize, total);
        int toIndex = (int) Math.min(fromIndex + pageSize, total);

        Page<Warehouses> resultPage = new Page<>(pageNum, pageSize, total);
        if (fromIndex < toIndex) {
            resultPage.setRecords(new ArrayList<>(allWarehouses.subList(fromIndex, toIndex)));
        } else {
            resultPage.setRecords(Collections.emptyList());
        }
        return resultPage;
    }

    private List<Warehouses> getOrLoadCachedWarehouses() {
        Object cached = redisCache.get(WAREHOUSES_CACHE_KEY);
        if (cached instanceof List<?>) {
            @SuppressWarnings("unchecked")
            List<Warehouses> list = (List<Warehouses>) cached;
            return new ArrayList<>(list);
        }

        QueryWrapper<Warehouses> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id");
        List<Warehouses> fromDb = this.baseMapper.selectList(queryWrapper);
        List<Warehouses> safeDbList = (fromDb != null) ? new ArrayList<>(fromDb) : new ArrayList<>();
        redisCache.set(WAREHOUSES_CACHE_KEY, new ArrayList<>(safeDbList), WAREHOUSES_TTL_MINUTES);
        return safeDbList;
    }

    @Override
    public String validate(Warehouses entity, String aNew) {
        if (entity == null) {
            return "Warehouse data cannot be empty";
        }
        if (!StringUtils.hasText(entity.getName())) {
            return "Warehouse name is required";
        }
        if (!StringUtils.hasText(entity.getCode())) {
            return "Warehouse code is required";
        }
        return "";
    }

    @Override
    public void evictWarehousesCache() {
        redisCache.evict(WAREHOUSES_CACHE_KEY);
    }
}