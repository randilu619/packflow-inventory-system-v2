/**
 * @filename:SysFieldDao 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import com.wonder.admin.domain.SysField;

/**   
 * @Description:TODO(模块字段管理数据访问层)
 *
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
@Mapper
public interface SysFieldDao extends BaseMapper<SysField> {

	public List<Map<String,Object>> getColumnMapList(String tableName);
	
	/**
	 * 获取数据库列表
	 * @return
	 */
	public List<Map<String,Object>> getTables();
	
	
	/**
	 * 获取数据库列表
	 * @return
	 */
	public List<Map<String,Object>> getTableFields(String tableName);
	
	
	/**
	 * 批量从数据表中获取字段，sortid=id
	 * @param menu_id
	 * @return
	 */
	int updateBatchSortId(Long menu_id);
	
}
