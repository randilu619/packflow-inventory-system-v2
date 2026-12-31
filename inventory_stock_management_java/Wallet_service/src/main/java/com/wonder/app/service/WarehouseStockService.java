package com.wonder.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wonder.app.domain.WarehouseStock;
import com.wonder.app.request.WarehouseStockRequest;

public interface WarehouseStockService extends IService<WarehouseStock> {

    public IPage<WarehouseStock> selectList(WarehouseStockRequest request, Page<WarehouseStock> page);

    String validate(WarehouseStock entity, String aNew);
}