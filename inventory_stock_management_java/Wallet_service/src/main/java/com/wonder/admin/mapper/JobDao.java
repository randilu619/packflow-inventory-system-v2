/**
 * @filename:JobDao 2022-9-28
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.Job;

/**   
 * @Description:TODO(任务管理数据访问层)
 * @author: Wonder
 * 
 */
@Mapper
public interface JobDao extends BaseMapper<Job> {

	
}
