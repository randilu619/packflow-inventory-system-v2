/**
 * @filename:SysAdmin 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import com.wonder.common.constants.Constants;

/**   
 * @Description:TODO(后台用户管理检索条件实体类)
 * 
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
@Data
public class SysAdminRequest implements Serializable {

	private static final long serialVersionUID = 16434354891411L;
	
	@ApiModelProperty(value = "当前页")
	private int page=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int limit= (int) Constants.DEFAULT_LIMIT;
	

	@ApiModelProperty(name = "name" , value = "真实姓名")
	private String name;

	@ApiModelProperty(name = "user" , value = "登录账户")
	private String user;
	
	@ApiModelProperty(name = "role_id" , value = "所属分组")
	private Long role_id;

	@ApiModelProperty(name = "type" , value = "用户类型")
	private Integer type;

	@ApiModelProperty(name = "status" , value = "状态")
	private Integer status;


}