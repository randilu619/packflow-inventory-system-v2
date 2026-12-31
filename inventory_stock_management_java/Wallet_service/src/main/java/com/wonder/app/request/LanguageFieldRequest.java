/**
 * @filename:LanguageField 2022-9-30
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.app.request;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import com.wonder.common.constants.Constants;


/**   
 * @Description:TODO(字段语言检索条件实体类)
 * 
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class LanguageFieldRequest implements Serializable {

	private static final long serialVersionUID = 16645076296042871L;
	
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
 	
	@ApiModelProperty(name = "controller_name" , value = "模块")
  	private String controller_name;	
	
	@ApiModelProperty(name = "table_name" , value = "表名")
  	private String table_name;	
	
	@ApiModelProperty(name = "table_column" , value = "表名")
  	private String table_column;	
	
	@ApiModelProperty(name = "table_key" , value = "记录ID")
  	private Long table_key;	
 	
	@ApiModelProperty(name = "code" , value = "使用语言")
  	private String code;	
 	
	@ApiModelProperty(name = "type" , value = "类型")
  	private String type;	
 	

}