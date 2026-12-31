/**
 * @filename:LogininforController 2022-3-2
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

import com.wonder.admin.domain.Logininfor;
import com.wonder.admin.service.LogininforService;
import com.wonder.admin.request.LogininforRequest;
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
import com.wonder.common.utils.ThreadLocalUtil;
import com.wonder.utils.DBUtils;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiImplicitParam;
/**   
 * 
 * <p>说明： 登录日志API接口层</P>
 * @version: 1.1.0
 * @author: Wonder
 * @time    2022-3-2
 *
 */
@Api(tags = "登录日志")
@RestController
@RequestMapping("/admin/Logininfor")
public class LogininforController {
	
	@Autowired
	private LogininforService logininforService;
	
	@Autowired
	private DBUtils dbUtils;
	@ApiOperation(value = "登录日志列表")
	@RequestMapping(value = "/index", method = RequestMethod.POST)
	public Map<String,Object> index(@RequestBody LogininforRequest logininforRequest) {
		Page<Logininfor> page = new Page<Logininfor>(logininforRequest.getPage(), logininforRequest.getLimit());
		IPage<Logininfor> list = logininforService.selectList(logininforRequest, page);
		
		Map<String,Object> retMap=new HashMap<>();
		retMap.put("data",CommonPage.restPage(list));
		
        Map<String,Object> smallTable=new HashMap<>();
        smallTable.put("login_names",dbUtils.getDropDownList("select user,name from sys_admin"));
        retMap.put("sql_field_data",smallTable);
  
		return AjaxMap.success(retMap);
	}
	
	/**
	 * @explain 获取sql语句定义的字段信息
	 * @param   对象参数：Logininfor
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/getFieldList")
	@ApiOperation(value = "获取sql语句定义的字段信息", notes = "作者：Wonder")
	public AjaxResult<Map<String,Object>> getFieldList(){
	    Map<String,Object> smallTable=new HashMap<>();
        smallTable.put("login_names",dbUtils.getDropDownList("select user,name from sys_admin"));
        return AjaxResult.success(smallTable);
	}
	
	/**
	 * @explain 修改单个字段值
	 * @param   对象参数：Logininfor
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/updateExt")
	@ApiOperation(value = "修改单个字段值", notes = "作者：Wonder")
	public AjaxResult<Logininfor> updateExt(@RequestBody Logininfor entity){
		if (null!=entity) {
			boolean rsg = logininforService.updateById(entity);
			if (rsg) {
				  return AjaxResult.success(MessageUtils.message("update.success"));
			  }else {
				  return AjaxResult.failed(MessageUtils.message("update.fail"));
			  }
		}else {
			return AjaxResult.failed(MessageUtils.message("update.not.exist"));
		}
	}
	
	/**
	 * @explain 添加
	 * @param   对象参数：Logininfor
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/add")
	@ApiOperation(value = "添加", notes = "作者：Wonder")
	public AjaxResult<Logininfor> add(@RequestBody Logininfor entity){

		if (null!=entity) {
		    String validate=logininforService.validate(entity,"new");
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);
			boolean rsg = logininforService.save(entity);
			if (rsg) {
				  return AjaxResult.success(MessageUtils.message("insert.success"));
			  }else {
				  return AjaxResult.failed(MessageUtils.message("insert.fail"));
			  }
		}else {
			return AjaxResult.failed(MessageUtils.message("insert.parameter.error"));
		}
	}
	
	/**
	 * @explain 查询对象  <swagger GET请求>
	 * @param   对象参数：id
	 * @return  JsonResult
	 * @author  Wonder
	 */
	@PostMapping("/getUpdateInfo")
	@ApiOperation(value = "获取登录日志对象", notes = "作者：Wonder")
	public AjaxResult<Logininfor> getUpdateInfo(@RequestBody Map<String,Object> map){
	    if(map==null) AjaxResult.failed(MessageUtils.message("input.parameter.error"));
		Long info_id=Long.parseLong(map.get("info_id").toString());
		  Logininfor logininfor=logininforService.getById(info_id);
		
		if (null!=logininfor ) {
			 return AjaxResult.success(logininfor);
		}else {
			 return AjaxResult.failed(MessageUtils.message("search.not.exist"));
		}
		
	}
	
	/**
	 * @explain 修改
	 * @param   对象参数：Logininfor
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/update")
	@ApiOperation(value = "修改", notes = "作者：Wonder")
	public AjaxResult<Logininfor> update(@RequestBody Logininfor entity){
		if (null!=entity) {
		    String validate=logininforService.validate(entity,"update");
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);
			boolean rsg = logininforService.updateById(entity);
			if (rsg) {
				  return AjaxResult.success(MessageUtils.message("update.success"));
			  }else {
				  return AjaxResult.failed(MessageUtils.message("update.fail"));
			  }
		}else {
			return AjaxResult.failed(MessageUtils.message("update.not.exist"));
		}
	}
	
	/**
	 * @explain 删除对象
	 * @param   对象参数：id
	 * @return  JsonResult
	 * @author  Wonder
	 */
	@PostMapping("/delete")
	@ApiOperation(value = "删除", notes = "作者：Wonder")
	public AjaxResult<Logininfor> delete(@RequestBody Map<String,Object> map){
		if(map==null)return AjaxResult.failed(MessageUtils.message("search.not.exist"));
		String ids=map.get("info_id").toString();
		String[] deleteIds=StringUtils.split(ids, ',');
		List<Long> idList=new ArrayList<>(); 
		for(int i=0;i<deleteIds.length;i++)
		{
			idList.add( Long.parseLong(deleteIds[i]));//整数数组
		}

	    boolean rsg = logininforService.removeBatchByIds(idList);
	    if (rsg) {
		    return AjaxResult.success(MessageUtils.message("delete.success"));
	    }else {
		   return AjaxResult.failed(MessageUtils.message("delete.fail"));
	    }
		
	}
	
	/**
	 * @explain 查看对象明细  
	 * @param   对象参数：id
	 * @return  JsonResult
	 * @author  Wonder
	 */
	@PostMapping("/detail")
	@ApiOperation(value = "获取登录日志对象明细", notes = "作者：Wonder")
	public AjaxResult<Logininfor> detail(@RequestBody Map<String,Object> map){
	    if(map==null) AjaxResult.failed(MessageUtils.message("input.parameter.error"));
		Long info_id=Long.parseLong(map.get("info_id").toString());
		Logininfor logininfor=logininforService.getById(info_id);
		if (null!=logininfor ) {	
			 return AjaxResult.success(logininfor);
		}else {
			 return AjaxResult.failed(MessageUtils.message("search.not.exist"));
		}
		
	}
	
	/**
	 * @explain 导出数据
	 * @param   对象参数：Logininfor
	 * @return  Map<String,Object>
	 * @author  Wonder
	 */
	@PostMapping("/dumpdata")
	@ApiOperation(value = "导出数据", notes = "作者：Wonder")
	public Map<String,Object> dumpdata(@RequestBody LogininforRequest logininforRequest) {
		return logininforService.dumpdata(logininforRequest);
	}
	
	
}