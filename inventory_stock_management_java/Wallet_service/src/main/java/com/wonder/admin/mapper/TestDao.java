/**
 * @filename:TestDao 2022-9-21
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.Test;

/**   
 * @Description:TODO(测试模块数据访问层)
 * @author: Wonder
 * 
 */
@Mapper
public interface TestDao extends BaseMapper<Test> {

	
}
