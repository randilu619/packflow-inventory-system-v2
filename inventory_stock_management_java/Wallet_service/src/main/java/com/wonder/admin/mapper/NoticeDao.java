/**
 * @filename:NoticeDao 2022-2-24
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.Notice;

/**   
 * @Description:TODO(内部通知数据访问层)
 * @author: Wonder
 * 
 */
@Mapper
public interface NoticeDao extends BaseMapper<Notice> {

	
}
