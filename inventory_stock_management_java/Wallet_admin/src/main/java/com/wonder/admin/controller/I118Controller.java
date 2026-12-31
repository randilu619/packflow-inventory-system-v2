/**
 * @filename:I118Controller 2023-4-16
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.controller;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Date;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.wonder.admin.domain.I118;
import com.wonder.admin.domain.Language;
import com.wonder.admin.service.I118Service;
import com.wonder.admin.request.I118Request;
import com.wonder.admin.service.LanguageService;
import com.wonder.admin.tools.LanguageGenService;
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

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiImplicitParam;
/**   
 * 
 * <p>说明： 语言消息API接口层</P>
 * @version: 1.1.0
 * @author: Wonder
 * @time    2023-4-16
 *
 */
@Api(tags = "语言消息")
@RestController
@RequestMapping("/admin/I118")
public class I118Controller {
	
	@Autowired
	private I118Service i118Service;
	
	@ApiOperation(value = "语言消息列表")
	@RequestMapping(value = "/index", method = RequestMethod.POST)
	public Map<String,Object> index(@RequestBody I118Request i118Request) {
		Page<I118> page = new Page<I118>(i118Request.getPage(), i118Request.getLimit());
		IPage<I118> list = i118Service.selectList(i118Request, page);
		
		Map<String,Object> retMap=new HashMap<>();
		retMap.put("data",CommonPage.restPage(list));
		
  
		return AjaxMap.success(retMap);
	}
	
	/**
	 * @explain 修改排序开关
	 * @param   entity
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/updateExt")
	@ApiOperation(value = "修改排序开关", notes = "作者：Wonder")
	public AjaxResult<I118> updateExt(@RequestBody I118 entity){
		if (null!=entity) {
			boolean rsg = i118Service.updateById(entity);
			if (rsg) {
				  return AjaxResult.success("system.updateSuccess");
			  }else {
				  return AjaxResult.failed("system.updateFailed");
			  }
		}else {
			return AjaxResult.failed("system.parameterError");
		}
	}
	
	/**
	 * @explain 添加
	 * @param   entity
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/add")
	@ApiOperation(value = "添加", notes = "作者：Wonder")
	public AjaxResult<I118> add(@RequestBody I118 entity){

		if (null!=entity) {
		    
		    String validate=i118Service.validate(entity,"new");
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);    
			boolean rsg = i118Service.save(entity);
			if (rsg) {
				  return AjaxResult.success("system.insertSuccess");
			  }else {
				  return AjaxResult.failed("system.insertFailed");
			  }
		}else {
			return AjaxResult.failed("system.parameterError");
		}
	}
	
	/**
	 * @explain 查询对象  <swagger GET请求>
	 * @param   map 对象参数：id
	 * @return  JsonResult
	 * @author  Wonder
	 */
	@PostMapping("/getUpdateInfo")
	@ApiOperation(value = "获取语言消息对象", notes = "作者：Wonder")
	public AjaxResult<I118> getUpdateInfo(@RequestBody Map<String,Object> map){
	    if(map==null) return AjaxResult.failed("system.parameterError");
		Long id=Long.parseLong(map.get("id").toString());		
		 I118 i118=i118Service.getById(id);
		
		if (null!=i118 ) {
			 return AjaxResult.success(i118);
		}else {
			 return AjaxResult.failed("system.parameterError");
		}
		
	}
	
	/**
	 * @explain 修改
	 * @param   entity
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/update")
	@ApiOperation(value = "修改", notes = "作者：Wonder")
	public AjaxResult<I118> update(@RequestBody I118 entity){
		if (null!=entity) {
		    String validate=i118Service.validate(entity,"update");
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);
			boolean rsg = i118Service.updateById(entity);
			if (rsg) {
				  return AjaxResult.success("system.updateSuccess");
			  }else {
				  return AjaxResult.failed("system.updateFailed");
			  }
		}else {
			return AjaxResult.failed("system.parameterError");
		}
	}
	
	/**
	 * @explain 删除
	 * @param   map 对象参数：id
	 * @return  JsonResult
	 * @author  Wonder
	 */
	@PostMapping("/delete")
	@ApiOperation(value = "删除", notes = "作者：Wonder")
	public AjaxResult<I118> delete(@RequestBody Map<String,Object> map){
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

	    boolean rsg = i118Service.removeBatchByIds(idList);
	    if (rsg) {
		    return AjaxResult.success("system.deleteSuccess");
	    }else {
		   return AjaxResult.failed("system.deleteFailed");
	    }
		
	}
	
	/**
	 * @explain 查看对象明细  
	 * @param   map 对象参数：id
	 * @return  JsonResult
	 * @author  Wonder
	 */
	@PostMapping("/detail")
	@ApiOperation(value = "获取语言消息对象明细", notes = "作者：Wonder")
	public AjaxResult<I118> detail(@RequestBody Map<String,Object> map){
	    if(map==null) return AjaxResult.failed("system.parameterError");
		Long id=Long.parseLong(map.get("id").toString());		
		I118 i118=i118Service.getById(id);
		if (null!=i118 ) {	
			 return AjaxResult.success(i118);
		}else {
			 return AjaxResult.failed("system.parameterError");
		}
		
	}

	@Autowired
	LanguageGenService languageGenService;

	@Autowired
	LanguageService languageService;
	/**
	 * @explain 生成ADMIN文件
	 * @param   entity
	 * @author  Wonder
	 */
	@PostMapping("/updateAdminlanguage")
	@ApiOperation(value = "生成ADMIN文件", notes = "作者：Wonder")
	public AjaxResult<Object> updateAdminlanguage(@RequestBody I118 entity){

		List<Language> languages=languageService.list(new QueryWrapper<Language>().eq("status", 1));
		for (Language language : languages) {
			languageGenService.getLanguageJson(language.getCode());
		}
		return AjaxResult.success();
	}

	/**
	 * @explain 生成UNIAPP文件
	 * @param   entity
	 * @author  Wonder
	 */
	@PostMapping("/updateUniAppLanguage")
	@ApiOperation(value = "生成UNIAPP文件", notes = "作者：Wonder")
	public AjaxResult<Object> updateUniAppLanguage(@RequestBody I118 entity){
		List<Language> languages=languageService.list(new QueryWrapper<Language>().eq("status", 1));
		for (Language language : languages) {
			languageGenService.getLanguageJsonUniApp(language.getCode());
		}

		return AjaxResult.success();
	}
	
	
}