/**
 * @filename:I118Service 2023-4-16
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;
import com.wonder.admin.domain.I118;
import com.wonder.admin.request.I118Request;
import com.wonder.common.common.AjaxResult;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Map;
/**   
 * @Description:TODO(语言消息服务层)
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
public interface I118Service extends IService<I118> {

    
    /**
     * 验证语言消息信息
     * 
     * @param i118
     * @param type
     * @return 结果
     */
    public String validate(I118 i118,String type);   
   
	
	 /**
	 * Description:语言消息分页返回
	 * @param request//检索条件
	 * @param page//分页参数
	 * @return IPage<I118>   //分页记录
	 */
    public IPage<I118> selectList(I118Request request, Page<I118> page);
    
	
}
