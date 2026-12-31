/**
 * @filename:JobLog 2022-9-28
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
 * @Description:TODO(任务日志实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@ApiModel(value="任务日志对象", description="任务日志表")
public class JobLogVo implements Serializable {

	private static final long serialVersionUID = 1664335117994166L;
	
	@ApiModelProperty(name = "id" , value = "编号")
	private Long id;
    
	@ApiModelProperty(name = "job_name" , value = "任务名称")
	private String job_name;
    
	@ApiModelProperty(name = "job_group" , value = "任务组名")
	private String job_group;
    
	@ApiModelProperty(name = "module" , value = "执行模块")
	private String module;
    
	@ApiModelProperty(name = "invoke_target" , value = "调用目标字符串")
	private String invoke_target;
    
	@ApiModelProperty(name = "job_message" , value = "日志信息")
	private String job_message;
    
	@ApiModelProperty(name = "status" , value = "执行状态")
	private Integer status;
    
	@ApiModelProperty(name = "exception_info" , value = "异常信息")
	private String exception_info;
    
	@ApiModelProperty(name = "create_time" , value = "创建时间")
	private Date create_time;
    

}
