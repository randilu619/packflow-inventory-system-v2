/**
 * @filename:Parameter 2023-4-17
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;


/**   
 * @Description:TODO(参数配置实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@ApiModel(value="参数配置对象", description="参数配置表")
public class ParameterVo implements Serializable {

	private static final long serialVersionUID = 1681687147705473L;
	
	@ApiModelProperty(name = "id" , value = "编号")
    private Long id;
    
	@ApiModelProperty(name = "name" , value = "参数名称")
    private String name;
    
	@ApiModelProperty(name = "module" , value = "模块")
    private String module;
    
	@ApiModelProperty(name = "title" , value = "参数标题")
    private String title;
    
	@ApiModelProperty(name = "language" , value = "使用语言")
    private String language;
    
	@ApiModelProperty(name = "tip" , value = "参数描述")
    private String tip;
    
	@ApiModelProperty(name = "type" , value = "参数类型")
    private String type;
    
	@ApiModelProperty(name = "value" , value = "参数键值")
    private String value;
    
	@ApiModelProperty(name = "content" , value = "参数字典数据")
    private String content;
    
	@ApiModelProperty(name = "rule" , value = "验证规则")
    private String rule;
    
	@ApiModelProperty(name = "extend" , value = "参数扩展属性")
    private String extend;
    
	@ApiModelProperty(name = "remark" , value = "备注")
    private String remark;
    

}
