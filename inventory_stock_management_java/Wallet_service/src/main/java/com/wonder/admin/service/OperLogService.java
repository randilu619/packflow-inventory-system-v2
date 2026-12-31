/**
 * @filename:OperLogService 2022-2-21
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;

import com.wonder.admin.domain.OperLog;
import com.wonder.admin.request.OperLogRequest;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Map;
/**   
 * @Description:TODO(操作日志服务层)
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
public interface OperLogService extends IService<OperLog> {

    
    /**
     * 验证操作日志信息
     * 
     * @param OperLog信息
     * @return 结果
     */
    public String validate(OperLog operLog);
    
	 /**
	 * Description:操作日志分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    public IPage<OperLog> selectList(OperLogRequest request, Page<OperLog> page);
    
	
}