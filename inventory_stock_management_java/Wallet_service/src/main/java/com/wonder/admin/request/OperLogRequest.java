/**
 * @filename:OperLog 2022-2-21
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
 * @Description:TODO(操作日志检索条件实体类)
 * 
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class OperLogRequest implements Serializable {

	private static final long serialVersionUID = 54021476082181501L;
	
	@ApiModelProperty(value = "当前页")
	private int page=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int limit= (int) Constants.DEFAULT_LIMIT;
	
	@ApiModelProperty(name = "oper_id" , value = "编号")
  	private Long oper_id;	
 	
	@ApiModelProperty(name = "business_type" , value = "业务类型")
  	private Integer business_type;	
 	
	@ApiModelProperty(name = "operator_type" , value = "操作类别")
  	private Integer operator_type;	
 	
	@ApiModelProperty(name = "user_id" , value = "操作人员")
  	private Long user_id;	
 	
	@ApiModelProperty(name = "create_time" , value = "操作时间")
  	private Date[] create_time;
 	

}