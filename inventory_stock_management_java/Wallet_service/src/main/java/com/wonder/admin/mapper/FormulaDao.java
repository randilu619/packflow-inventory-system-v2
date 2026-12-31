/**
 * @filename:FormulaDao 2022-3-5
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.Formula;

/**   
 * @Description:TODO(编号管理数据访问层)
 * @author: Wonder
 * 
 */
@Mapper
public interface FormulaDao extends BaseMapper<Formula> {

	
}
