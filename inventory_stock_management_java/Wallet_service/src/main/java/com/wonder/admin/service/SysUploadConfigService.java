/**
 * @filename:SysUploadConfigService 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;

import com.wonder.admin.domain.SysUploadConfig;
import com.wonder.admin.request.SysUploadConfigRequest;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
/**   
 * @Description:TODO(上传参数配置服务层)
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
public interface SysUploadConfigService extends IService<SysUploadConfig> {

 /**
     * 修改上传参数配置信息
     * 
     * @param SysUploadConfig信息
     * @return 结果
     */
    public int updateEx(SysUploadConfig sysUploadConfig);
    
    
     /**
	 * Description:上传参数配置分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    public IPage<SysUploadConfig> selectList(SysUploadConfigRequest request, Page<SysUploadConfig> page);
	
}