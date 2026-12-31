/**
 * @filename:NoticeController 2022-2-24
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

import com.wonder.admin.domain.Notice;
import com.wonder.admin.service.NoticeService;
import com.wonder.admin.request.NoticeRequest;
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
 * <p>说明： 内部通知API接口层</P>
 * @version: 1.1.0
 * @author: Wonder
 * @time    2022-2-24
 *
 */
@Api(tags = "内部通知")
@RestController
@RequestMapping("/admin/Notice")
public class NoticeController {
	
	@Autowired
	private NoticeService noticeService;
	
	@Autowired
	private DBUtils dbUtils;
	@ApiOperation(value = "内部通知列表")
	@RequestMapping(value = "/index", method = RequestMethod.POST)
	public Map<String,Object> index(@RequestBody NoticeRequest noticeRequest) {
		Page<Notice> page = new Page<Notice>(noticeRequest.getPage(), noticeRequest.getLimit());
		IPage<Notice> list = noticeService.selectList(noticeRequest, page);
		
		Map<String,Object> retMap=new HashMap<>();
		retMap.put("data",CommonPage.restPage(list));
		
        Map<String,Object> smallTable=new HashMap<>();
        smallTable.put("create_bys",dbUtils.getDropDownList("select user_id,name from sys_admin"));
        smallTable.put("update_bys",dbUtils.getDropDownList("select user_id,name from sys_admin"));
        retMap.put("sql_field_data",smallTable);
  
		return AjaxMap.success(retMap);
	}
	
	/**
	 * @explain 获取sql语句定义的字段信息
	 * @param   对象参数：Notice
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/getFieldList")
	@ApiOperation(value = "获取sql语句定义的字段信息", notes = "作者：Wonder")
	public AjaxResult<Map<String,Object>> getFieldList(){
	    Map<String,Object> smallTable=new HashMap<>();
        smallTable.put("create_bys",dbUtils.getDropDownList("select user_id,name from sys_admin"));
        smallTable.put("update_bys",dbUtils.getDropDownList("select user_id,name from sys_admin"));
        return AjaxResult.success(smallTable);
	}
	
	/**
	 * @explain 修改单个字段值
	 * @param   对象参数：Notice
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/updateExt")
	@ApiOperation(value = "修改单个字段值", notes = "作者：Wonder")
	public AjaxResult<Notice> updateExt(@RequestBody Notice entity){
		if (null!=entity) {
			boolean rsg = noticeService.updateById(entity);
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
	 * @param   对象参数：Notice
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/add")
	@ApiOperation(value = "添加", notes = "作者：Wonder")
	public AjaxResult<Notice> add(@RequestBody Notice entity){

		if (null!=entity) {
            if(ThreadLocalUtil.get("id")!=null) {
		    	entity.setCreate_by(Long.parseLong(ThreadLocalUtil.get("id").toString()));
		    }
		    String validate=noticeService.validate(entity);
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);
			boolean rsg = noticeService.save(entity);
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
	@ApiOperation(value = "获取内部通知对象", notes = "作者：Wonder")
	public AjaxResult<Notice> getUpdateInfo(@RequestBody Map<String,Object> map){
	    if(map==null) AjaxResult.failed(MessageUtils.message("input.parameter.error"));
		Long notice_id=Long.parseLong(map.get("notice_id").toString());
	    
		Notice notice=noticeService.getById(notice_id);
		
		if (null!=notice ) {
			 return AjaxResult.success(notice);
		}else {
			 return AjaxResult.failed(MessageUtils.message("search.not.exist"));
		}
		
	}
	
	/**
	 * @explain 修改
	 * @param   对象参数：Notice
	 * @return  Boolean
	 * @author  Wonder
	 */
	@PostMapping("/update")
	@ApiOperation(value = "修改", notes = "作者：Wonder")
	public AjaxResult<Notice> update(@RequestBody Notice entity){
		if (null!=entity) {
		   if(ThreadLocalUtil.get("id")!=null) {
		    	entity.setUpdate_by(Long.parseLong(ThreadLocalUtil.get("id").toString()));
		    }
		    String validate=noticeService.validate(entity);
		    if(StringUtils.hasText(validate))
		         return AjaxResult.failed(validate);
			boolean rsg = noticeService.updateById(entity);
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
	public AjaxResult<Notice> delete(@RequestBody Map<String,Object> map){
		if(map==null)return AjaxResult.failed(MessageUtils.message("search.not.exist"));
		String ids=map.get("notice_id").toString();
		String[] deleteIds=StringUtils.split(ids, ',');
		List<Long> idList=new ArrayList<>(); 
		for(int i=0;i<deleteIds.length;i++)
		{
			idList.add( Long.parseLong(deleteIds[i]));//整数数组
		}

	    boolean rsg = noticeService.removeBatchByIds(idList);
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
	@ApiOperation(value = "获取内部通知对象明细", notes = "作者：Wonder")
	public AjaxResult<Notice> detail(@RequestBody Map<String,Object> map){
	    if(map==null) AjaxResult.failed(MessageUtils.message("input.parameter.error"));
		Long notice_id=Long.parseLong(map.get("notice_id").toString());
	    
		Notice notice=noticeService.getById(notice_id);
		if (null!=notice ) {	
			 return AjaxResult.success(notice);
		}else {
			 return AjaxResult.failed(MessageUtils.message("search.not.exist"));
		}
		
	}
	
	/**
	 * @explain 获取后台通知信息
	 * @param 对象参数：Notice
	 * @return Boolean
	 * @author LuZhongren
	 * @time 2022年1月27日
	 */
	@PostMapping("/getNotice")
	@ApiOperation(value = "获取基本配置信息", notes = "作者：LuZhongren")
	public AjaxResult<Map<String, Object>> getNotice() {
		
		Map<String, Object> res = new HashMap<>();

		res.put("keyword", StringUtils.split(res.get("keyword").toString(), ','));
		res.put("water_alpha", Integer.parseInt(res.get("water_alpha").toString()));
		return AjaxResult.success(res);
	} 
	
	
}