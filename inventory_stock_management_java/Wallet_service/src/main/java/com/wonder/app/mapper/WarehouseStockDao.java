package com.wonder.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wonder.app.domain.WarehouseStock;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WarehouseStockDao extends BaseMapper<WarehouseStock> {
}