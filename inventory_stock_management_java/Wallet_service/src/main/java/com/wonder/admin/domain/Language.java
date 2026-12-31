/**
 * @filename:Language 2023-4-16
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
import java.util.Date;
import com.baomidou.mybatisplus.annotation.FieldFill;

/**   
 * @Description:TODO(语言管理实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sys_language")
@ApiModel(value="sys_language对象", description="语言管理表")
public class Language extends Model<Language> {

	private static final long serialVersionUID = 1681652637266124L;
	
	@TableId(value ="id", type = IdType.AUTO)
	@ApiModelProperty(name = "id" , value = "编号")
    private Long id;
    
    @TableField(value = "name") 	
	@ApiModelProperty(name = "name" , value = "语言名称")
    private String name;
    
    @TableField(value = "code") 	
	@ApiModelProperty(name = "code" , value = "语言编码")
    private String code;
    
    @TableField(value = "simple_code") 	
	@ApiModelProperty(name = "simple_code" , value = "语言简码")
    private String simple_code;
    
    @TableField(value = "country_code") 	
	@ApiModelProperty(name = "country_code" , value = "国家码")
    private Long country_code;
    
    @TableField(value = "afterfix") 	
	@ApiModelProperty(name = "afterfix" , value = "对应字段后缀")
    private String afterfix;
    
    @TableField(value = "status") 	
	@ApiModelProperty(name = "status" , value = "状态")
    private Integer status;
    
    @TableField(value = "is_default") 	
	@ApiModelProperty(name = "is_default" , value = "是否默认")
    private Integer is_default;
    
    @TableField(value = "remark") 	
	@ApiModelProperty(name = "remark" , value = "备注")
    private String remark;
    
	@TableField(value = "create_time",fill=FieldFill.INSERT) 
	@ApiModelProperty(name = "create_time" , value = "时间日期")
    private Date create_time;
    

	@Override
    public Serializable pkVal() {
        return this.id;
    }
   
}
