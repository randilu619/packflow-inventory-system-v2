/**
 * @filename:LanguageFieldServiceImpl 2022-9-30
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.app.service.impl;

import com.wonder.app.domain.LanguageField;
import com.wonder.app.mapper.LanguageFieldDao;
import com.wonder.app.service.LanguageFieldService;
import com.wonder.app.request.LanguageFieldRequest;
import com.wonder.common.utils.StringUtils;
import com.wonder.common.utils.MessageUtils;
import com.wonder.common.common.AjaxMap;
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
 * @Description:TODO(字段语言服务实现)
 *
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Service
public class LanguageFieldServiceImpl  extends ServiceImpl<LanguageFieldDao, LanguageField> implements LanguageFieldService  {

    /**
     * 验证字段语言信息
     * 
     * @param LanguageField信息
     * @return 结果
     */
    @Override
    public String validate(LanguageField languageField,String type){
    
    
       return "";
    }
    
    /**
	 * Description:字段语言分页返回
	 * @request:检索条件
	 * @page：分页参数
	 * @return:分页记录
	 */
	@Override 
	public IPage<LanguageField> selectList(LanguageFieldRequest request, Page<LanguageField> page){
	    QueryWrapper<LanguageField> queryWrapper = new QueryWrapper<>();
	    
	    if (null != request.getId()) {
	       queryWrapper.eq("id", request.getId());
	      }               
             
        if (StringUtils.hasText(request.getController_name())) {
			    queryWrapper.eq("controller_name", request.getController_name());
		    } 
        
        if (StringUtils.hasText(request.getTable_name())) {
		    queryWrapper.eq("table_name", request.getTable_name());
	    } 
        
        if (StringUtils.hasText(request.getTable_column())) {
		    queryWrapper.eq("table_column", request.getTable_column());
	    } 
        
        if (request.getTable_key()!=null) {
		    queryWrapper.eq("table_key", request.getTable_key());
	    } 
             
        if (StringUtils.hasText(request.getCode())) {
			    queryWrapper.eq("code", request.getCode());
		    } 
             
        if (StringUtils.hasText(request.getType())) {
			    queryWrapper.eq("type", request.getType());
		    } 
             
    
	    if(StringUtils.hasText(request.getOrder()) && StringUtils.hasText(request.getSort())){
	        if(request.getOrder().equals("desc")) {
	        		queryWrapper.orderByDesc(request.getSort());
	        }else {
	        		queryWrapper.orderByAsc(request.getSort());
	        }
	    }else{
			queryWrapper.orderByDesc("id");	
		}    		
		Page<LanguageField> selectPage = this.baseMapper.selectPage(page, queryWrapper);

		return selectPage;
      }
        
    
	
}