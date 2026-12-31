/**
 * @filename:Baseconfig 2022-2-22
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

import java.io.Serializable;





/**   
 * @Description:TODO(系统配置管理实体类)
 * 
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_config")
@ApiModel(value="config对象", description="系统配置管理表")
public class Baseconfig extends Model<Baseconfig> {

	private static final long serialVersionUID = 1643435334240L;
	
	@TableId(value ="id", type = IdType.AUTO)
	@ApiModelProperty(name = "id" , value = "编号")
	private Integer id;
    
 	@TableField(value = "name")
	@ApiModelProperty(name = "name" , value = "配置名")
	private String name;
    
 	@TableField(value = "data")
	@ApiModelProperty(name = "data" , value = "配置值")
	private String data;
    

	@Override
    public Serializable pkVal() {
        return this.id;
    }
}
