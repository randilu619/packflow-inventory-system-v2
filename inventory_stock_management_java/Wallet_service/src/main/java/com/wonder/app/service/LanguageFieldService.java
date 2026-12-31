/**
 * @filename:LanguageFieldService 2022-9-30
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.app.service;

import com.wonder.app.domain.LanguageField;
import com.wonder.app.request.LanguageFieldRequest;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Map;
/**   
 * @Description:TODO(字段语言服务层)
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
public interface LanguageFieldService extends IService<LanguageField> {

    
    /**
     * 验证字段语言信息
     * 
     * @param LanguageField信息
     * @return 结果
     */
    public String validate(LanguageField languageField,String type);
    
	 /**
	 * Description:字段语言分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
    public IPage<LanguageField> selectList(LanguageFieldRequest request, Page<LanguageField> page);
    
	
}