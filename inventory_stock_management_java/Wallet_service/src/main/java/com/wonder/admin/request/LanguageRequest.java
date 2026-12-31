/**
 * @filename:Language 2023-4-16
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
 * @Description:TODO(语言管理检索条件实体类)
 * 
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class LanguageRequest implements Serializable {

	private static final long serialVersionUID = 16816526372661241L;
	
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
 	
	@ApiModelProperty(name = "name" , value = "语言名称")
  	private String name;	
 	
	@ApiModelProperty(name = "code" , value = "语言编码")
  	private String code;	
 	

}