/**
 * @filename:BaseconfigDao 2022-2-22
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.Baseconfig;

/**   
 * @Description:TODO(基本配置数据访问层)
 * @author: Wonder
 * 
 */
@Mapper
public interface BaseconfigDao extends BaseMapper<Baseconfig> {

	
}
