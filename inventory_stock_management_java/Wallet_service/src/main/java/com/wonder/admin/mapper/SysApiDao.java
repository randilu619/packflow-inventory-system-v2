/**
 * @filename:ApiDao 2022-9-25
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.SysApi;

/**   
 * @Description:TODO(API接口数据访问层)
 * @author: Wonder
 * 
 */
@Mapper
public interface SysApiDao extends BaseMapper<SysApi> {

	
}
