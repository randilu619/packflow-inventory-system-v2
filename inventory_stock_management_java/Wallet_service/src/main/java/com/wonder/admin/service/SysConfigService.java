/**
 * @filename:SysConfigService 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;

import com.wonder.admin.domain.SysConfig;
import com.wonder.admin.request.SysConfigRequest;

import java.util.Map;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
/**   
 * @Description:TODO(系统配置管理服务层)
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
public interface SysConfigService extends IService<SysConfig> {

 /**
     * 修改系统配置管理信息
     * 
     * @param SysConfig信息
     * @return 结果
     */
    public int updateEx(SysConfig sysConfig);
    
    
     /**
	 * Description:系统配置管理分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    public IPage<SysConfig> selectList(SysConfigRequest request, Page<SysConfig> page);


	/**
	 * 获取基本配置KEY-Value结构
	 * @return
	 */
	Map<String, Object> getSysConfig();


	/**
	 * 获取配置
	 * @return
	 */
	String getKey(String key);


	/**
	 * 从Cache中获取配置值
	 * @param key
	 * @return
	 */
	String getCacheKey(String key);
	
}