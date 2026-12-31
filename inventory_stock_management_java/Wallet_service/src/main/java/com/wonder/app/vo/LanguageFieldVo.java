/**
 * @filename:LanguageField 2022-9-30
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.app.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;


/**   
 * @Description:TODO(字段语言实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@ApiModel(value="字段语言对象", description="字段语言表")
public class LanguageFieldVo implements Serializable {

	private static final long serialVersionUID = 1664507629604287L;
	
	@ApiModelProperty(name = "id" , value = "编号")
	private Long id;
    
	@ApiModelProperty(name = "controller_name" , value = "模块")
	private String controller_name;
    
	@ApiModelProperty(name = "table_name" , value = "表名")
	private String table_name;
    
	@ApiModelProperty(name = "table_column" , value = "字段名")
	private String table_column;
    
	@ApiModelProperty(name = "table_key" , value = "记录ID")
	private Long table_key;
    
	@ApiModelProperty(name = "code" , value = "使用语言")
	private String code;
    
	@ApiModelProperty(name = "type" , value = "类型")
	private String type;
    
	@ApiModelProperty(name = "tip" , value = "描述")
	private String tip;
    
	@ApiModelProperty(name = "content" , value = "内容")
	private String content;
    
	@ApiModelProperty(name = "extend" , value = "扩展属性")
	private String extend;
    
	@ApiModelProperty(name = "remark" , value = "备注")
	private String remark;
    

}
