package com.wonder.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wonder.app.domain.Warehouses;
import com.wonder.app.request.WarehousesRequest;

public interface WarehousesService extends IService<Warehouses> {

    IPage<Warehouses> selectList(WarehousesRequest request, Page<Warehouses> page);

    String validate(Warehouses entity, String aNew);

    void evictWarehousesCache();
}