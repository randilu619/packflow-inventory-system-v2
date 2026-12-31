/**
 * @filename:OperLogDao 2022-2-21
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.OperLog;

/**   
 * @Description:TODO(操作日志数据访问层)
 * @author: Wonder
 * 
 */
@Mapper
public interface OperLogDao extends BaseMapper<OperLog> {

	
}
