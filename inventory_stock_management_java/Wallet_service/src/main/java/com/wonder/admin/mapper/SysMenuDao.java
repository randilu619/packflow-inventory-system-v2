/**
 * @filename:SysMenuDao 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.SysMenu;

/**   
 * @Description:TODO(菜单管理数据访问层)
 *
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
@Mapper
public interface SysMenuDao extends BaseMapper<SysMenu> {

 
	
}
