/**
 * @filename:ApiController 2022-9-25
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

import com.wonder.admin.constant.Parameters;
import com.wonder.admin.domain.SysApi;
import com.wonder.admin.request.SysApiRequest;
import com.wonder.admin.service.SysApiService;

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
import com.alibaba.fastjson.JSON;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiImplicitParam;
/**   
 * 
 * <p>说明： API接口API接口层</P>
 * @version: 1.1.0
 * @author: Wonder
 * @time    2022-9-25
 *
 */
@Api(tags = "API接口")
@RestController
@RequestMapping("/admin/Api")
public class SysApiController {
	
	@Autowired
	private SysApiService apiService;
	

	
	@ApiOperation(value = "API接口列表")
	@RequestMapping(value = "/index", method = RequestMethod.POST)
	public Map<String,Object> index(@RequestBody SysApiRequest apiRequest) {
		Long menu_id = apiRequest.getMenu_id();
		if (menu_id == null)
			return AjaxMap.failed(MessageUtils.message("input.parameter.error"));
		Page<SysApi> page = new Page<SysApi>(apiRequest.getPage(), apiRequest.getLimit());
		IPage<SysApi> list = apiService.selectList(apiRequest, page);
		
		Map<String,Object> retMap=new HashMap<>();
		retMap.put("data",CommonPage.restPage(list));
		retMap.put("actionList", Parameters.actionList());
	
		
  
		return AjaxMap.success(retMap);
	}
	
	/**
	 * @explain 修改排序开关
	 * @param   对象参数：Api
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/updateExt")
	@ApiOperation(value = "修改排序开关", notes = "作者：Wonder")
	public AjaxResult<SysApi> updateExt(@RequestBody SysApi entity){
		if (null!=entity) {
			boolean rsg = apiService.updateById(entity);
			if (rsg) {
				  return AjaxResult.success("update.success");
			  }else {
				  return AjaxResult.formatFailed("update.fail");
			  }
		}else {
			return AjaxResult.formatFailed("update.not.exist");
		}
	}
	
	/**
	 * @explain 添加
	 * @param   对象参数：Api
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/add")
	@ApiOperation(value = "添加", notes = "作者：Wonder")
	public AjaxResult<SysApi> add(@RequestBody SysApi entity){

		if (null!=entity) {
		    if(entity.getParameters()!=null)
		        entity.setParameters_table(JSON.toJSONString(entity.getParameters()));
		    
		    String validate=apiService.validate(entity,"new");
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);    
			boolean rsg = apiService.save(entity);
			if (rsg) {
				  return AjaxResult.formatSuccess("insert.success");
			  }else {
				  return AjaxResult.formatFailed("insert.fail");
			  }
		}else {
			return AjaxResult.formatFailed("insert.parameter.error");
		}
	}
	
	/**
	 * @explain 查询对象  <swagger GET请求>
	 * @param   对象参数：id
	 * @return  JsonResult
	 * @author  Wonder
	 */
	@PostMapping("/getUpdateInfo")
	@ApiOperation(value = "获取API接口对象", notes = "作者：Wonder")
	public AjaxResult<SysApi> getUpdateInfo(@RequestBody Map<String,Object> map){
	    if(map==null) AjaxResult.failed(MessageUtils.message("input.parameter.error"));
		Long id=Long.parseLong(map.get("id").toString());		
		SysApi api=apiService.getById(id);
		if(api.getParameters_table()!=null)
		    api.setParameters(JSON.parseObject(api.getParameters_table()
		    ,new ArrayList<Map<String, Object>>().getClass()));
		
		if (null!=api ) {
			 return AjaxResult.success(api);
		}else {
			 return AjaxResult.failed(MessageUtils.message("search.not.exist"));
		}
		
	}
	
	/**
	 * @explain 修改
	 * @param   对象参数：Api
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/update")
	@ApiOperation(value = "修改", notes = "作者：Wonder")
	public AjaxResult<SysApi> update(@RequestBody SysApi entity){
		if (null!=entity) {
		    if(entity.getParameters()!=null)
		        entity.setParameters_table(JSON.toJSONString(entity.getParameters()));
		    String validate=apiService.validate(entity,"update");
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);
			boolean rsg = apiService.updateById(entity);
			if (rsg) {
				  return AjaxResult.formatSuccess("update.success");
			  }else {
				  return AjaxResult.formatFailed("update.fail");
			  }
		}else {
			return AjaxResult.formatFailed("update.not.exist");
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
	public AjaxResult<SysApi> delete(@RequestBody Map<String,Object> map){
		if(map==null)return AjaxResult.formatFailed("search.not.exist");
		String ids=map.get("id").toString();
		ids=StringUtils.remove(ids, '[');
		ids=StringUtils.remove(ids, ']');
		String[] deleteIds=StringUtils.split(ids, ',');
		List<Long> idList=new ArrayList<>(); 
		for(int i=0;i<deleteIds.length;i++)
		{
			idList.add( Long.parseLong(deleteIds[i].trim()));//整数数组
		}

	    boolean rsg = apiService.removeBatchByIds(idList);
	    if (rsg) {
		    return AjaxResult.formatSuccess("delete.success");
	    }else {
		   return AjaxResult.formatFailed("delete.fail");
	    }
		
	}
	
	
}