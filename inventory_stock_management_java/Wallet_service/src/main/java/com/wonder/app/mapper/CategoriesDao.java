package com.wonder.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wonder.app.domain.Categories;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoriesDao extends BaseMapper<Categories> {
}
