package com.wonder.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wonder.app.domain.Products;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductsDao extends BaseMapper<Products> {
}