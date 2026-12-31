/**
 * @filename:LanguageServiceImpl 2023-4-16
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.service.impl;

import com.wonder.admin.domain.Language;
import com.wonder.admin.mapper.LanguageDao;
import com.wonder.admin.service.LanguageService;
import com.wonder.admin.request.LanguageRequest;
import com.wonder.common.utils.StringUtils;
import com.wonder.common.utils.MessageUtils;
import com.wonder.common.common.AjaxResult;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

/**   
 * @Description:TODO(语言管理服务实现)
 *
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Service
public class LanguageServiceImpl  extends ServiceImpl<LanguageDao, Language> implements LanguageService  {

    /**
     * 验证语言管理信息
     * 
     * @param language
     * @param type
     * @return String
     */
    @Override
    public String validate(Language language,String type){
    
    
       return "";
    }
    
    
    /**
	 * Description:语言管理分页返回
	 * @param request //检索条件
	 * @param page //分页参数
	 * @return IPage<Language>   //分页记录
	 */
	@Override 
	public IPage<Language> selectList(LanguageRequest request, Page<Language> page){
	    LambdaQueryWrapper<Language> lambdaQueryWrapper = new LambdaQueryWrapper<>();
	    
	    if (null != request.getId()) {
	       lambdaQueryWrapper.eq(Language::getId, request.getId());
	      }               
             
        if (StringUtils.hasText(request.getName())) {
			    lambdaQueryWrapper.like(Language::getName, request.getName()); 
		    } 
             
        if (StringUtils.hasText(request.getCode())) {
			    lambdaQueryWrapper.eq(Language::getCode, request.getCode());
		    } 
             
        
		lambdaQueryWrapper.orderByDesc(Language::getId);	
		Page<Language> selectPage = this.baseMapper.selectPage(page, lambdaQueryWrapper);
		return selectPage;
    }
        
    
	
}