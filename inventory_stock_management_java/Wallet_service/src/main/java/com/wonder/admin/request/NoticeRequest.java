/**
 * @filename:Notice 2022-2-24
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
 * @Description:TODO(内部通知检索条件实体类)
 * 
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class NoticeRequest implements Serializable {

	private static final long serialVersionUID = 56710629292642721L;
	
	@ApiModelProperty(value = "当前页")
	private int page=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int limit= (int) Constants.DEFAULT_LIMIT;
	
	@ApiModelProperty(name = "notice_type" , value = "公告类型")
  	private Integer notice_type;	
 	
	@ApiModelProperty(name = "status" , value = "公告状态")
  	private Integer status;	
 	

}