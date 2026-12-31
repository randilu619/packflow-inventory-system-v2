/**
 * @filename:Api 2022-9-25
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
 * @Description:TODO(API接口检索条件实体类)
 * 
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SysApiRequest implements Serializable {

	private static final long serialVersionUID = 16640615487834101L;
	
	@ApiModelProperty(value = "当前页")
	private int page=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int limit= (int) Constants.DEFAULT_LIMIT;
	
	@ApiModelProperty(value = "排序列名")
	private String sort;
	
	@ApiModelProperty(value = "排序方式")
	private String order;
	
	@ApiModelProperty(name = "id" , value = "编号")
  	private Long id;	
	
	@ApiModelProperty(name = "menu_id" , value = "编号")
  	private Long menu_id;	
 	

}