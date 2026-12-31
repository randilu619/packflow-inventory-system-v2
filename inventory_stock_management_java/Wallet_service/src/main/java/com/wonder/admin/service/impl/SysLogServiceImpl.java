/**
 * @filename:SysLogServiceImpl 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2018 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service.impl;

import com.wonder.admin.domain.SysLog;
import com.wonder.admin.mapper.SysLogDao;
import com.wonder.admin.service.SysLogService;
import com.wonder.admin.request.SysLogRequest;
import com.wonder.common.utils.StringUtils;

import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;


/**   
 * @Description:TODO(操作日志管理服务实现)
 *
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
@Service
public class SysLogServiceImpl  extends ServiceImpl<SysLogDao, SysLog> implements SysLogService  {

   /**
     * 修改操作日志管理信息
     * 
     * @param SysLog信息
     * @return 结果
     */
    @Override
    public int updateEx(SysLog sysLog){
       if(sysLog!=null)
		     return this.baseMapper.updateById(sysLog);
       return 0;
    }
    
    
    /**
	 * Description:操作日志管理分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
	@Override 
	public IPage<SysLog> selectList(SysLogRequest request, Page<SysLog> page){
	    LambdaQueryWrapper<SysLog> lambdaQueryWrapper = new LambdaQueryWrapper<>();
	    if (null != request.getId()) {
	       lambdaQueryWrapper.eq(SysLog::getId, request.getId());
	      }               
        if (StringUtils.isNotBlank(request.getApplication_name())) {
			lambdaQueryWrapper.eq(SysLog::getApplication_name, request.getApplication_name());
		} 
        if (StringUtils.isNotBlank(request.getUsername())) {
			lambdaQueryWrapper.eq(SysLog::getUsername, request.getUsername());
		} 
        if (StringUtils.isNotBlank(request.getUrl())) {
			lambdaQueryWrapper.eq(SysLog::getUrl, request.getUrl());
		} 
        if (StringUtils.isNotBlank(request.getIp())) {
			lambdaQueryWrapper.eq(SysLog::getIp, request.getIp());
		} 
        if (StringUtils.isNotBlank(request.getUseragent())) {
			lambdaQueryWrapper.eq(SysLog::getUseragent, request.getUseragent());
		} 
        if (StringUtils.isNotBlank(request.getContent())) {
			lambdaQueryWrapper.eq(SysLog::getContent, request.getContent());
		} 
        if (StringUtils.isNotBlank(request.getErrmsg())) {
			lambdaQueryWrapper.eq(SysLog::getErrmsg, request.getErrmsg());
		} 
	 
        
		lambdaQueryWrapper.orderByDesc(SysLog::getId);	
		Page<SysLog> selectPage = this.baseMapper.selectPage(page, lambdaQueryWrapper);

		return selectPage;
    }
    
	
}