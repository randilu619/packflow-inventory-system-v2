package com.wonder.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wonder.app.domain.WarehouseStock;
import com.wonder.app.mapper.WarehouseStockDao;
import com.wonder.app.request.WarehouseStockRequest;
import com.wonder.app.service.WarehouseStockService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class WarehouseStockServiceImpl extends ServiceImpl<WarehouseStockDao, WarehouseStock> implements WarehouseStockService {

    @Override
    public IPage<WarehouseStock> selectList(WarehouseStockRequest request, Page<WarehouseStock> page) {
        QueryWrapper<WarehouseStock> queryWrapper = new QueryWrapper<>();

        if (request != null) {
            if (request.getId() != null) {
                queryWrapper.eq("id", request.getId());
            }

            if (request.getProduct_id() != null) {
                queryWrapper.eq("product_id", request.getProduct_id());
            }

            if (request.getWarehouse_id() != null) {
                queryWrapper.eq("warehouse_id", request.getWarehouse_id());
            }
        }

        queryWrapper.orderByDesc("id");

        return this.baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    public String validate(WarehouseStock entity, String aNew) {
        if (entity == null) {
            return "Warehouse stock data cannot be empty";
        }
        if (entity.getProduct_id() == null) {
            return "Product ID is required";
        }
        if (entity.getWarehouse_id() == null) {
            return "Warehouse ID is required";
        }
        if (entity.getQuantity() == null || entity.getQuantity().compareTo(BigDecimal.ZERO) < 0) {
            return "Quantity cannot be negative";
        }
        if (entity.getReserved_quantity() != null && entity.getReserved_quantity().compareTo(BigDecimal.ZERO) < 0) {
            return "Reserved quantity cannot be negative";
        }
        return "";
    }
}