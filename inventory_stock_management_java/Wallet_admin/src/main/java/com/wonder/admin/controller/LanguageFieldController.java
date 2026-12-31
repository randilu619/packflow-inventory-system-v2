/**
 * @filename:LanguageFieldController 2022-9-30
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.controller;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.wonder.app.domain.LanguageField;
import com.wonder.app.service.LanguageFieldService;
import com.wonder.app.request.LanguageFieldRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.wonder.common.common.AjaxMap;
import com.wonder.common.common.AjaxResult;
import com.wonder.common.common.CommonPage;
import com.wonder.common.utils.MessageUtils;
import com.wonder.common.utils.StringUtils;
import com.wonder.utils.DBUtils;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiImplicitParam;
/**   
 * 
 * <p>说明： 字段语言API接口层</P>
 * @version: 1.1.0
 * @author: Wonder
 * @time    2022-9-30
 *
 */
@Api(tags = "字段语言")
@RestController
@RequestMapping("/app/LanguageField")
public class LanguageFieldController {
	
	@Autowired
	private LanguageFieldService languageFieldService;
	
	@Autowired
	private DBUtils dbUtils;
	
	@ApiOperation(value = "字段语言列表")
	@RequestMapping(value = "/index", method = RequestMethod.POST)
	public Map<String,Object> index(@RequestBody LanguageFieldRequest languageFieldRequest) {
		Page<LanguageField> page = new Page<LanguageField>(languageFieldRequest.getPage(), languageFieldRequest.getLimit());
		IPage<LanguageField> list = languageFieldService.selectList(languageFieldRequest, page);
		
		Map<String,Object> retMap=new HashMap<>();
		retMap.put("data",CommonPage.restPage(list));
		
        Map<String,Object> smallTable=new HashMap<>();
        smallTable.put("controller_names",dbUtils.getDropDownList("select controller_name,title from sys_menu where table_name not like 'sys%' and create_code=1"));
        smallTable.put("codes",dbUtils.getDropDownList("select code,name from sn_language"));
        retMap.put("sql_field_data",smallTable);
  
		return AjaxMap.success(retMap);
	}
	
	/**
	 * @explain 获取sql语句定义的字段信息
	 * @param   对象参数：LanguageField
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/getFieldList")
	@ApiOperation(value = "获取sql语句定义的字段信息", notes = "作者：Wonder")
	public AjaxResult<Map<String,Object>> getFieldList(){
	    Map<String,Object> smallTable=new HashMap<>();
        smallTable.put("controller_names",dbUtils.getDropDownList("select controller_name,title from sys_menu where table_name not like 'sys%' and create_code=1"));
        smallTable.put("codes",dbUtils.getDropDownList("select code,name from sn_language"));
        return AjaxResult.success(smallTable);
	}
	
	/**
	 * @explain 修改排序开关
	 * @param   对象参数：LanguageField
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/updateExt")
	@ApiOperation(value = "修改排序开关", notes = "作者：Wonder")
	public AjaxResult<LanguageField> updateExt(@RequestBody LanguageField entity){
		if (null!=entity) {
			boolean rsg = languageFieldService.updateById(entity);
			if (rsg) {
				  return AjaxResult.success("system.success");
			  }else {
				  return AjaxResult.failed("system.fail");
			  }
		}else {
			return AjaxResult.failed("system.parameterError");
		}
	}
	
	/**
	 * @explain 添加
	 * @param   对象参数：LanguageField
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/add")
	@ApiOperation(value = "添加", notes = "作者：Wonder")
	public AjaxResult<LanguageField> add(@RequestBody LanguageField entity){

		if (null!=entity) {
		    
		    String validate=languageFieldService.validate(entity,"new");
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);    
			boolean rsg = languageFieldService.save(entity);
			if (rsg) {
				  return AjaxResult.success("system.success");
			  }else {
				  return AjaxResult.failed("system.fail");
			  }
		}else {
			return AjaxResult.failed("system.parameterError");
		}
	}
	
	/**
	 * @explain 查询对象  <swagger GET请求>
	 * @param   对象参数：id
	 * @return  JsonResult
	 * @author  Wonder
	 */
	@PostMapping("/getUpdateInfo")
	@ApiOperation(value = "获取字段语言对象", notes = "作者：Wonder")
	public AjaxResult<LanguageField> getUpdateInfo(@RequestBody Map<String,Object> map){
	    if(map==null) AjaxResult.failed("system.parameterError");
		Long id=Long.parseLong(map.get("id").toString());		
		 LanguageField languageField=languageFieldService.getById(id);
		
		if (null!=languageField ) {
			 return AjaxResult.success(languageField);
		}else {
			 return AjaxResult.failed("system.parameterError");
		}
		
	}
	
	/**
	 * @explain 修改
	 * @param   对象参数：LanguageField
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/update")
	@ApiOperation(value = "修改", notes = "作者：Wonder")
	public AjaxResult<LanguageField> update(@RequestBody LanguageField entity){
		if (null!=entity) {
		    String validate=languageFieldService.validate(entity,"update");
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);
			boolean rsg = languageFieldService.updateById(entity);
			if (rsg) {
				  return AjaxResult.success("system.success");
			  }else {
				  return AjaxResult.failed("system.fail");
			  }
		}else {
			return AjaxResult.failed("system.parameterError");
		}
	}
	
	/**
	 * @explain 删除
	 * @param   对象参数：id
	 * @return  JsonResult
	 * @author  Wonder
	 */
	@PostMapping("/delete")
	@ApiOperation(value = "删除", notes = "作者：Wonder")
	public AjaxResult<LanguageField> delete(@RequestBody Map<String,Object> map){
		if(map==null)return AjaxResult.failed("system.parameterError");
		String ids=map.get("id").toString();
		ids=StringUtils.remove(ids, '[');
		ids=StringUtils.remove(ids, ']');
		String[] deleteIds=StringUtils.split(ids, ',');
		List<Long> idList=new ArrayList<>(); 
		for(int i=0;i<deleteIds.length;i++)
		{
			idList.add( Long.parseLong(deleteIds[i].trim()));//整数数组
		}

	    boolean rsg = languageFieldService.removeBatchByIds(idList);
	    if (rsg) {
		    return AjaxResult.success("system.success");
	    }else {
		   return AjaxResult.failed("system.fail");
	    }
		
	}
	
	/**
	 * @explain 查看对象明细  
	 * @param   对象参数：id
	 * @return  JsonResult
	 * @author  Wonder
	 */
	@PostMapping("/detail")
	@ApiOperation(value = "获取字段语言对象明细", notes = "作者：Wonder")
	public AjaxResult<LanguageField> detail(@RequestBody Map<String,Object> map){
	    if(map==null) AjaxResult.failed("system.parameterError");
		Long id=Long.parseLong(map.get("id").toString());		
		LanguageField languageField=languageFieldService.getById(id);
		if (null!=languageField ) {	
			 return AjaxResult.success(languageField);
		}else {
			 return AjaxResult.failed("system.parameterError");
		}
		
	}
	
	/**
	 * @explain 复制添加
	 * @param   对象参数：LanguageField
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/clone")
	@ApiOperation(value = "复制添加", notes = "作者：Wonder")
	public AjaxResult<LanguageField> clone(@RequestBody LanguageField entity){

		if (null!=entity) {
		    
		    String validate=languageFieldService.validate(entity,"new");
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);    
			boolean rsg = languageFieldService.save(entity);
			if (rsg) {
				  return AjaxResult.success("system.success");
			  }else {
				  return AjaxResult.failed("system.fail");
			  }
		}else {
			return AjaxResult.failed("system.parameterError");
		}
	}
	
	
}