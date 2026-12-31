/**
 * @filename:SysLogService 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;

import com.wonder.admin.domain.SysLog;
import com.wonder.admin.request.SysLogRequest;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
/**   
 * @Description:TODO(操作日志管理服务层)
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
public interface SysLogService extends IService<SysLog> {

 /**
     * 修改操作日志管理信息
     * 
     * @param SysLog信息
     * @return 结果
     */
    public int updateEx(SysLog sysLog);
    
    
     /**
	 * Description:操作日志管理分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    public IPage<SysLog> selectList(SysLogRequest request, Page<SysLog> page);
	
}