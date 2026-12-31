/**
 * @filename:LanguageService 2023-4-16
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service;
import com.wonder.admin.domain.Language;
import com.wonder.admin.request.LanguageRequest;
import com.wonder.common.common.AjaxResult;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.Map;
/**   
 * @Description:TODO(语言管理服务层)
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
public interface LanguageService extends IService<Language> {

    
    /**
     * 验证语言管理信息
     * 
     * @param language
     * @param type
     * @return 结果
     */
    public String validate(Language language,String type);   
   
	
	 /**
	 * Description:语言管理分页返回
	 * @param request//检索条件
	 * @param page//分页参数
	 * @return IPage<Language>   //分页记录
	 */
    public IPage<Language> selectList(LanguageRequest request, Page<Language> page);
    
	
}
