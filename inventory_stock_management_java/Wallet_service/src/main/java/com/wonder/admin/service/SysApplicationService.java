/**
 * @filename:SysApplicationService 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;

import com.wonder.admin.domain.SysApplication;
import com.wonder.admin.request.SysApplicationRequest;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
/**   
 * @Description:TODO(应用管理服务层)
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
public interface SysApplicationService extends IService<SysApplication> {

 /**
     * 修改应用管理信息
     * 
     * @param SysApplication信息
     * @return 结果
     */
    public int updateEx(SysApplication sysApplication);
    
    
     /**
	 * Description:应用管理分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    public IPage<SysApplication> selectList(SysApplicationRequest request, Page<SysApplication> page);
	
}