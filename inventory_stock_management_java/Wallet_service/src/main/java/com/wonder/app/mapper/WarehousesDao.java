package com.wonder.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wonder.app.domain.Warehouses;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WarehousesDao extends BaseMapper<Warehouses> {
}