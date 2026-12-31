/**
 * @filename:OperLog 2022-2-21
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
 * @Description:TODO(操作日志实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@ApiModel(value="操作日志对象", description="操作日志表")
public class OperLogVo implements Serializable {

	private static final long serialVersionUID = 5402147608218150L;
	
	@ApiModelProperty(name = "oper_id" , value = "编号")
	private Long oper_id;
    
	@ApiModelProperty(name = "title" , value = "模块标题")
	private String title;
    
	@ApiModelProperty(name = "business_type" , value = "业务类型")
	private Integer business_type;
    
	@ApiModelProperty(name = "method" , value = "方法名称")
	private String method;
    
	@ApiModelProperty(name = "request_method" , value = "请求方式")
	private String request_method;
    
	@ApiModelProperty(name = "operator_type" , value = "操作类别")
	private Integer operator_type;
    
	@ApiModelProperty(name = "user_id" , value = "操作人员")
	private Long user_id;
    
	@ApiModelProperty(name = "dept_name" , value = "部门名称")
	private String dept_name;
    
	@ApiModelProperty(name = "oper_url" , value = "请求URL")
	private String oper_url;
    
	@ApiModelProperty(name = "oper_ip" , value = "主机地址")
	private String oper_ip;
    
	@ApiModelProperty(name = "oper_location" , value = "操作地点")
	private String oper_location;
    
	@ApiModelProperty(name = "oper_param" , value = "请求参数")
	private String oper_param;
    
	@ApiModelProperty(name = "json_result" , value = "返回参数")
	private String json_result;
    
	@ApiModelProperty(name = "status" , value = "操作状态")
	private Integer status;
    
	@ApiModelProperty(name = "error_msg" , value = "错误消息")
	private String error_msg;
    
	@ApiModelProperty(name = "create_time" , value = "操作时间")
	private Date create_time;
    

}
