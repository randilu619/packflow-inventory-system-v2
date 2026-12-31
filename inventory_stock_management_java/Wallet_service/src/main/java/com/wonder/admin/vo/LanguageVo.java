/**
 * @filename:Language 2023-4-16
 * @project Wonder Java前后台分离框架  1.1.0
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;


/**   
 * @Description:TODO(语言管理实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@ApiModel(value="语言管理对象", description="语言管理表")
public class LanguageVo implements Serializable {

	private static final long serialVersionUID = 1681652637266124L;
	
	@ApiModelProperty(name = "id" , value = "编号")
    private Long id;
    
	@ApiModelProperty(name = "name" , value = "语言名称")
    private String name;
    
	@ApiModelProperty(name = "code" , value = "语言编码")
    private String code;
    
	@ApiModelProperty(name = "simple_code" , value = "语言简码")
    private String simple_code;
    
	@ApiModelProperty(name = "country_code" , value = "国家码")
    private Long country_code;
    
	@ApiModelProperty(name = "afterfix" , value = "对应字段后缀")
    private String afterfix;
    
	@ApiModelProperty(name = "status" , value = "状态")
    private Integer status;
    
	@ApiModelProperty(name = "is_default" , value = "是否默认")
    private Integer is_default;
    
	@ApiModelProperty(name = "remark" , value = "备注")
    private String remark;
    
	@ApiModelProperty(name = "create_time" , value = "时间日期")
    private Date create_time;
    

}
