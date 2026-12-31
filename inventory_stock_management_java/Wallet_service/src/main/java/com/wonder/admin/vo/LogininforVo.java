/**
 * @filename:Logininfor 2022-3-2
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
 * @Description:TODO(登录日志实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@ApiModel(value="登录日志对象", description="登录日志表")
public class LogininforVo implements Serializable {

	private static final long serialVersionUID = 6192676604319593L;
	
	@ApiModelProperty(name = "info_id" , value = "ID")
	private Long info_id;
    
	@ApiModelProperty(name = "login_name" , value = "登录账号")
	private String login_name;
    
	@ApiModelProperty(name = "ipaddr" , value = "登录IP地址")
	private String ipaddr;
    
	@ApiModelProperty(name = "login_location" , value = "登录地点")
	private String login_location;
    
	@ApiModelProperty(name = "browser" , value = "浏览器类型")
	private String browser;
    
	@ApiModelProperty(name = "os" , value = "操作系统")
	private String os;
    
	@ApiModelProperty(name = "status" , value = "登录状态")
	private Integer status;
    
	@ApiModelProperty(name = "msg" , value = "提示消息")
	private String msg;
    
	@ApiModelProperty(name = "login_time" , value = "访问时间")
	private Date login_time;
    

}
