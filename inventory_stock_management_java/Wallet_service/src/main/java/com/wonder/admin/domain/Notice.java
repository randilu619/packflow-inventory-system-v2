/**
 * @filename:Notice 2022-2-24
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
 * @Description:TODO(内部通知实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sys_admin_notice")
@ApiModel(value="sys_admin_notice对象", description="内部通知表")
public class Notice extends Model<Notice> {

	private static final long serialVersionUID = 5671062929264272L;
	
	@TableId(value ="notice_id", type = IdType.AUTO)  
	@ApiModelProperty(name = "notice_id" , value = "编号")
    private Long notice_id;
    
    @TableField(value = "notice_title") 	
	@ApiModelProperty(name = "notice_title" , value = "公告标题")
    private String notice_title;
    
    @TableField(value = "notice_type") 	
	@ApiModelProperty(name = "notice_type" , value = "公告类型")
    private Integer notice_type;
    
    @TableField(value = "notice_content") 	
	@ApiModelProperty(name = "notice_content" , value = "公告内容")
    private String notice_content;
    
    @TableField(value = "status") 	
	@ApiModelProperty(name = "status" , value = "公告状态")
    private Integer status;
    
    @TableField(value = "create_by") 	
	@ApiModelProperty(name = "create_by" , value = "创建者")
    private Long create_by;
    
	@TableField(value = "create_time",fill=FieldFill.INSERT) 
	@ApiModelProperty(name = "create_time" , value = "创建时间")
    private Date create_time;
    
    @TableField(value = "update_by") 	
	@ApiModelProperty(name = "update_by" , value = "更新者")
    private Long update_by;
    
 	@TableField(value = "update_time",fill=FieldFill.UPDATE) 
	@ApiModelProperty(name = "update_time" , value = "更新时间")
    private Date update_time;
    
    @TableField(value = "remark") 	
	@ApiModelProperty(name = "remark" , value = "备注")
    private String remark;
    

	@Override
    public Serializable pkVal() {
        return this.notice_id;
    }
   
}
