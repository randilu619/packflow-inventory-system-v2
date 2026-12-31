/**
 * @filename:Parameter 2023-4-17
 * Copyright(c) 2022 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.domain;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import java.io.Serializable;

/**   
 * @Description:TODO(参数配置实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sys_parameter")
@ApiModel(value="sys_parameter对象", description="参数配置表")
public class Parameter extends Model<Parameter> {

	private static final long serialVersionUID = 1681687147705473L;
	
    @TableField(value = "id") 	
	@ApiModelProperty(name = "id" , value = "编号")
    private Long id;
    
    @TableField(value = "name") 	
	@ApiModelProperty(name = "name" , value = "参数名称")
    private String name;
    
    @TableField(value = "module") 	
	@ApiModelProperty(name = "module" , value = "模块")
    private String module;
    
    @TableField(value = "title") 	
	@ApiModelProperty(name = "title" , value = "参数标题")
    private String title;
    
    @TableField(value = "language") 	
	@ApiModelProperty(name = "language" , value = "使用语言")
    private String language;
    
    @TableField(value = "tip") 	
	@ApiModelProperty(name = "tip" , value = "参数描述")
    private String tip;
    
    @TableField(value = "type") 	
	@ApiModelProperty(name = "type" , value = "参数类型")
    private String type;
    
    @TableField(value = "value") 	
	@ApiModelProperty(name = "value" , value = "参数键值")
    private String value;
    
    @TableField(value = "content") 	
	@ApiModelProperty(name = "content" , value = "参数字典数据")
    private String content;
    
    @TableField(value = "rule") 	
	@ApiModelProperty(name = "rule" , value = "验证规则")
    private String rule;
    
    @TableField(value = "extend") 	
	@ApiModelProperty(name = "extend" , value = "参数扩展属性")
    private String extend;
    
    @TableField(value = "remark") 	
	@ApiModelProperty(name = "remark" , value = "备注")
    private String remark;
    

	@Override
    public Serializable pkVal() {
        return this.id;
    }
   
}
