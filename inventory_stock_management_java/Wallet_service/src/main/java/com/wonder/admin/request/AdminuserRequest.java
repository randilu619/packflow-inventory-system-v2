/**
 * @filename:Adminuser 2022-2-27
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.request;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import com.wonder.common.constants.Constants;


/**   
 * @Description:TODO(后台用户检索条件实体类)
 * 
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class AdminuserRequest implements Serializable {

	private static final long serialVersionUID = 59297031607249121L;
	
	@ApiModelProperty(value = "当前页")
	private int page=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int limit= (int) Constants.DEFAULT_LIMIT;
	
	@ApiModelProperty(name = "user_id" , value = "编号")
  	private Long user_id;	
 	
	@ApiModelProperty(name = "name" , value = "用户姓名")
  	private String name;	
 	
	@ApiModelProperty(name = "user" , value = "用户名")
  	private String user;	
 	
	@ApiModelProperty(name = "role_id" , value = "所属角色")
  	private Integer role_id;	
 	
	@ApiModelProperty(name = "status" , value = "状态")
  	private Integer status;	
 	

}