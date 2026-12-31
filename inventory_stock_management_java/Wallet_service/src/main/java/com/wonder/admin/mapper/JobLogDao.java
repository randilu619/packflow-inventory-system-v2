/**
 * @filename:JobLogDao 2022-9-28
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.JobLog;

/**   
 * @Description:TODO(任务日志数据访问层)
 * @author: Wonder
 * 
 */
@Mapper
public interface JobLogDao extends BaseMapper<JobLog> {

	
}
