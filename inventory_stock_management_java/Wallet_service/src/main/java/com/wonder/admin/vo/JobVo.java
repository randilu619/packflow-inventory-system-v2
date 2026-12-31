/**
 * @filename:Job 2022-9-28
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;


/**   
 * @Description:TODO(任务管理实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@ApiModel(value="任务管理对象", description="任务管理表")
public class JobVo implements Serializable {

	private static final long serialVersionUID = 1664335111322745L;
	
	@ApiModelProperty(name = "job_id" , value = "编号")
	private Long job_id;
    
	@ApiModelProperty(name = "job_name" , value = "任务名称")
	private String job_name;
    
	@ApiModelProperty(name = "job_group" , value = "任务组名")
	private String job_group;
    
	@ApiModelProperty(name = "module" , value = "执行模块")
	private String module;
    
	@ApiModelProperty(name = "invoke_target" , value = "调用目标字符串")
	private String invoke_target;
    
	@ApiModelProperty(name = "cron_expression" , value = "cron执行表达式")
	private String cron_expression;
    
	@ApiModelProperty(name = "misfire_policy" , value = "计划执行错误策略")
	private Integer misfire_policy;
    
	@ApiModelProperty(name = "concurrent" , value = "是否并发执行")
	private Integer concurrent;
    
	@ApiModelProperty(name = "status" , value = "状态")
	private Integer status;
    
	@ApiModelProperty(name = "create_by" , value = "创建者")
	private Long create_by;
    
	@ApiModelProperty(name = "create_time" , value = "创建时间")
	private Date create_time;
    
	@ApiModelProperty(name = "update_by" , value = "更新者")
	private Long update_by;
    
	@ApiModelProperty(name = "update_time" , value = "更新时间")
	private Date update_time;
    
	@ApiModelProperty(name = "remark" , value = "备注信息")
	private String remark;
    

}
