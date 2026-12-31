/**
 * @filename:ParameterDao 2023-4-17
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.Parameter;

/**   
 * @Description:TODO(参数配置数据访问层)
 * @author: Wonder
 * 
 */
@Mapper
public interface ParameterDao extends BaseMapper<Parameter> {

	
}
