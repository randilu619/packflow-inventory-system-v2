/**
 * @filename:I118 2023-4-16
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
 * @Description:TODO(语言消息检索条件实体类)
 * 
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class I118Request implements Serializable {

	private static final long serialVersionUID = 16816544318621081L;
	
	@ApiModelProperty(value = "当前页")
	private int page=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int limit= (int) Constants.DEFAULT_LIMIT;
	
	@ApiModelProperty(value = "排序列名")
	private String sort;
	
	@ApiModelProperty(value = "排序方式")
	private String order;
	
	@ApiModelProperty(value = "语言")
	private String language;
	
	@ApiModelProperty(name = "id" , value = "编号")
  	private Long id;	
 	
	@ApiModelProperty(name = "message_id" , value = "消息ID")
  	private String message_id;	
 	
	@ApiModelProperty(name = "name" , value = "名称")
  	private String name;	
 	

}