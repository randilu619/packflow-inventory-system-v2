/**
 * @filename:FormulaController 2022-3-5
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.controller;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.wonder.admin.domain.Formula;
import com.wonder.admin.service.FormulaService;
import com.wonder.admin.request.FormulaRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wonder.common.common.AjaxMap;
import com.wonder.common.common.AjaxResult;
import com.wonder.common.common.CommonPage;
import com.wonder.common.utils.MessageUtils;
import com.wonder.common.utils.StringUtils;
import com.wonder.common.utils.ThreadLocalUtil;
import com.wonder.utils.DBUtils;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**   
 * 
 * <p>说明： 编号管理API接口层</P>
 * @version: 1.1.0
 * @author: Wonder
 * @time    2022-3-5
 *
 */
@Api(tags = "编号管理")
@RestController
@RequestMapping("/admin/Formula")
public class FormulaController {
	
	@Autowired
	private FormulaService formulaService;
	
	@Autowired
	private DBUtils dbUtils;
	@ApiOperation(value = "编号管理列表")
	@RequestMapping(value = "/index", method = RequestMethod.POST)
	public Map<String,Object> index(@RequestBody FormulaRequest formulaRequest) {
		Page<Formula> page = new Page<Formula>(formulaRequest.getPage(), formulaRequest.getLimit());
		IPage<Formula> list = formulaService.selectList(formulaRequest, page);
		
		Map<String,Object> retMap=new HashMap<>();
		retMap.put("data",CommonPage.restPage(list));
		
        Map<String,Object> smallTable=new HashMap<>();
        smallTable.put("create_bys",dbUtils.getDropDownList("select user_id,name from sys_admin"));
        retMap.put("sql_field_data",smallTable);
  
		return AjaxMap.success(retMap);
	}
	
	/**
	 * @explain 获取sql语句定义的字段信息
	 * @param   对象参数：Formula
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/getFieldList")
	@ApiOperation(value = "获取sql语句定义的字段信息", notes = "作者：Wonder")
	public AjaxResult<Map<String,Object>> getFieldList(){
	    Map<String,Object> smallTable=new HashMap<>();
        smallTable.put("create_bys",dbUtils.getDropDownList("select user_id,name from sys_admin"));
        return AjaxResult.success(smallTable);
	}
	
	/**
	 * @explain 修改单个字段值
	 * @param   对象参数：Formula
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/updateExt")
	@ApiOperation(value = "修改单个字段值", notes = "作者：Wonder")
	public AjaxResult<Formula> updateExt(@RequestBody Formula entity){
		if (null!=entity) {
			boolean rsg = formulaService.updateById(entity);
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
	 * @param   对象参数：Formula
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/add")
	@ApiOperation(value = "添加", notes = "作者：Wonder")
	public AjaxResult<Formula> add(@RequestBody Formula entity){

		if (null!=entity) {
            if(ThreadLocalUtil.get("id")!=null) {
		    	entity.setCreate_by(Long.parseLong(ThreadLocalUtil.get("id").toString()));
		    }
		    String validate=formulaService.validate(entity,"new");
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);
			boolean rsg = formulaService.save(entity);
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
	@ApiOperation(value = "获取编号管理对象", notes = "作者：Wonder")
	public AjaxResult<Formula> getUpdateInfo(@RequestBody Map<String,Object> map){
	    if(map==null) AjaxResult.failed(MessageUtils.message("input.parameter.error"));
		String formula_id=map.get("formula_id").toString();   
		 Formula formula=formulaService.getById(formula_id);
		
		if (null!=formula ) {
			 return AjaxResult.success(formula);
		}else {
			 return AjaxResult.failed(MessageUtils.message("search.not.exist"));
		}
		
	}
	
	/**
	 * @explain 修改
	 * @param   对象参数：Formula
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/update")
	@ApiOperation(value = "修改", notes = "作者：Wonder")
	public AjaxResult<Formula> update(@RequestBody Formula entity){
		if (null!=entity) {
		   if(ThreadLocalUtil.get("id")!=null) {
		    	entity.setUpdate_by(Long.parseLong(ThreadLocalUtil.get("id").toString()));
		    }
		    String validate=formulaService.validate(entity,"update");
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);
			boolean rsg = formulaService.updateById(entity);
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
	public AjaxResult<Formula> delete(@RequestBody Map<String,Object> map){
		if(map==null)return AjaxResult.failed(MessageUtils.message("search.not.exist"));
		String ids=map.get("formula_id").toString();
		String[] deleteIds=StringUtils.split(ids, ',');
		List<String> idList=new ArrayList<>(); 
		for(int i=0;i<deleteIds.length;i++)
		{
			idList.add(deleteIds[i]);//整数数组
		}

	    boolean rsg = formulaService.removeBatchByIds(idList);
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
	@ApiOperation(value = "获取编号管理对象明细", notes = "作者：Wonder")
	public AjaxResult<Formula> detail(@RequestBody Map<String,Object> map){
	    if(map==null) AjaxResult.failed(MessageUtils.message("input.parameter.error"));
		String formula_id=map.get("formula_id").toString();   
		Formula formula=formulaService.getById(formula_id);
		if (null!=formula ) {	
			 return AjaxResult.success(formula);
		}else {
			 return AjaxResult.failed(MessageUtils.message("search.not.exist"));
		}
		
	}
	
	/**
	 * @explain 获取编号  
	 * @param   对象参数：{key:keyname}
	 * @return  JsonResult
	 * @author  Wonder
	 */
	@PostMapping("/getKey")
	@ApiOperation(value = "获取编号", notes = "作者：Wonder")
	public Map<String, Object> getKey(@RequestBody Map<String,Object> map){
	    if(map==null) AjaxResult.failed(MessageUtils.message("input.parameter.error"));
		String key=map.get("key").toString();   
		String retKey=formulaService.getKey(key);
		return AjaxMap.success("key", retKey);		
	}
	
	
}