/**
 * @filename:LanguageDao 2023-4-16
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.Language;

/**   
 * @Description:TODO(语言管理数据访问层)
 * @author: Wonder
 * 
 */
@Mapper
public interface LanguageDao extends BaseMapper<Language> {

	
}
