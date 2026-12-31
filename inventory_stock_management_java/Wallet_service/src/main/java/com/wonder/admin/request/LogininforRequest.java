/**
 * @filename:Logininfor 2022-3-2
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.request;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.util.Date;
import com.wonder.common.constants.Constants;


/**   
 * @Description:TODO(登录日志检索条件实体类)
 * 
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class LogininforRequest implements Serializable {

	private static final long serialVersionUID = 61926766043195931L;
	
	@ApiModelProperty(value = "当前页")
	private int page=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int limit= (int) Constants.DEFAULT_LIMIT;
	
	@ApiModelProperty(name = "info_id" , value = "ID")
  	private Long info_id;	
 	
	@ApiModelProperty(name = "login_name" , value = "登录账号")
  	private String login_name;	
 	
	@ApiModelProperty(name = "status" , value = "登录状态")
  	private Integer status;	
 	
	@ApiModelProperty(name = "login_time" , value = "访问时间")
  	private Date[] login_time;
 	

}