/**
 * @filename:LogininforDao 2022-3-2
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.Logininfor;

/**   
 * @Description:TODO(登录日志数据访问层)
 * @author: Wonder
 * 
 */
@Mapper
public interface LogininforDao extends BaseMapper<Logininfor> {

	
}
