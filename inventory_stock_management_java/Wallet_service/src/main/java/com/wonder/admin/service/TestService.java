/**
 * @filename:TestService 2022-9-21
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;

import com.wonder.admin.domain.Test;
import com.wonder.admin.request.TestRequest;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Map;
/**   
 * @Description:TODO(测试模块服务层)
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
public interface TestService extends IService<Test> {

    
    /**
     * 验证测试模块信息
     * 
     * @param Test信息
     * @return 结果
     */
    public String validate(Test test,String type);
    
	 /**
	 * Description:测试模块分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    public IPage<Test> selectList(TestRequest request, Page<Test> page);
    
	
}