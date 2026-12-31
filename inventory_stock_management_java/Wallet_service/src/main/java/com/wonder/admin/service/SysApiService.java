/**
 * @filename:ApiService 2022-9-25
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;

import com.wonder.admin.domain.SysApi;
import com.wonder.admin.request.SysApiRequest;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Map;
/**   
 * @Description:TODO(API接口服务层)
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
public interface SysApiService extends IService<SysApi> {

    
    /**
     * 验证API接口信息
     * 
     * @param Api信息
     * @return 结果
     */
    public String validate(SysApi api,String type);
    
	 /**
	 * Description:API接口分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    public IPage<SysApi> selectList(SysApiRequest request, Page<SysApi> page);
    
	
}