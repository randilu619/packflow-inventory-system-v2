/**
 * @filename:LanguageFieldDao 2022-9-30
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wonder.app.domain.LanguageField;
import org.apache.ibatis.annotations.Mapper;

/**   
 * @Description:TODO(字段语言数据访问层)
 * @author: Wonder
 * 
 */
@Mapper
public interface LanguageFieldDao extends BaseMapper<LanguageField> {

	
}
