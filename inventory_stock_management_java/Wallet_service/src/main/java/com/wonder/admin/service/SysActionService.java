/**
 * @filename:SysActionService 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;

import com.wonder.admin.domain.SysAction;
import com.wonder.admin.request.SysActionRequest;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
/**   
 * @Description:TODO(模块方法管理服务层)
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
public interface SysActionService extends IService<SysAction> {

 /**
     * 修改模块方法管理信息
     * 
     * @param SysAction信息
     * @return 结果
     */
    public int updateEx(SysAction sysAction);
    
    
     /**
	 * Description:模块方法管理分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    public IPage<SysAction> selectList(SysActionRequest request, Page<SysAction> page);


	/**
	 * 获取JOIN列表参数
	 * @param actionList
	 * @return
	 */
	List<Map<String, Object>> getExtend(List<SysAction> actionList);


	/**
	 * 
	 * @param entity
	 * @return
	 */
	String validate(SysAction entity);
	
}