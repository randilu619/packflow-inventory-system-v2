package com.wonder.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wonder.app.domain.StockMovements;
import com.wonder.app.request.StockMovementsRequest;
import com.wonder.app.request.StockTransferRequest;

public interface StockMovementsService extends IService<StockMovements> {

    IPage<StockMovements> selectList(StockMovementsRequest request, Page<StockMovements> page);

    String validate(StockMovements entity, String aNew);

    String addStock(StockMovements entity);

    String removeStock(StockMovements entity);

    String transferStock(StockTransferRequest request);
}