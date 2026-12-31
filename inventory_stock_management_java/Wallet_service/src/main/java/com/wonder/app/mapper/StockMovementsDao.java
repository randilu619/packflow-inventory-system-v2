package com.wonder.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wonder.app.domain.StockMovements;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StockMovementsDao extends BaseMapper<StockMovements> {
}
