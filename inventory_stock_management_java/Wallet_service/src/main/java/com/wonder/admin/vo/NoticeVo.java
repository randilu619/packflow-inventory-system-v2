/**
 * @filename:Notice 2022-2-24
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
 * @Description:TODO(内部通知实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@ApiModel(value="内部通知对象", description="内部通知表")
public class NoticeVo implements Serializable {

	private static final long serialVersionUID = 5671062929264272L;
	
	@ApiModelProperty(name = "notice_id" , value = "编号")
	private Long notice_id;
    
	@ApiModelProperty(name = "notice_title" , value = "公告标题")
	private String notice_title;
    
	@ApiModelProperty(name = "notice_type" , value = "公告类型")
	private Integer notice_type;
    
	@ApiModelProperty(name = "notice_content" , value = "公告内容")
	private String notice_content;
    
	@ApiModelProperty(name = "status" , value = "公告状态")
	private Integer status;
    
	@ApiModelProperty(name = "create_by" , value = "创建者")
	private Long create_by;
    
	@ApiModelProperty(name = "create_time" , value = "创建时间")
	private Date create_time;
    
	@ApiModelProperty(name = "update_by" , value = "更新者")
	private Long update_by;
    
	@ApiModelProperty(name = "update_time" , value = "更新时间")
	private Date update_time;
    
	@ApiModelProperty(name = "remark" , value = "备注")
	private String remark;
    

}
