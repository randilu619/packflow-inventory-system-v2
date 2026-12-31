/**
 * @filename:Adminuser 2022-2-27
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
 * @Description:TODO(后台用户实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@ApiModel(value="后台用户对象", description="后台用户表")
public class AdminuserVo implements Serializable {

	private static final long serialVersionUID = 5929703160724912L;
	
	@ApiModelProperty(name = "user_id" , value = "编号")
	private Long user_id;
    
	@ApiModelProperty(name = "name" , value = "用户姓名")
	private String name;
    
	@ApiModelProperty(name = "user" , value = "用户名")
	private String user;
    
	@ApiModelProperty(name = "pwd" , value = "密码")
	private String pwd;
    
	@ApiModelProperty(name = "role_id" , value = "所属角色")
	private Integer role_id;
    
	@ApiModelProperty(name = "note" , value = "备注")
	private String note;
    
	@ApiModelProperty(name = "status" , value = "状态")
	private Integer status;
    
	@ApiModelProperty(name = "create_time" , value = "创建时间")
	private Date create_time;
    
	@ApiModelProperty(name = "role_name" , value = "所属分组")
	private String role_name;
    
	@ApiModelProperty(name = "google_secret" , value = "谷歌密钥")
	private String google_secret;
    
	@ApiModelProperty(name = "type" , value = "用户类型")
	private String type;
    
	@ApiModelProperty(name = "update_time" , value = "更新时间")
	private Date update_time;
    

}
