/**
 * @filename:Test 2022-9-21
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
 * @Description:TODO(测试模块实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@ApiModel(value="测试模块对象", description="测试模块表")
public class TestVo implements Serializable {

	private static final long serialVersionUID = 1663724953227023L;
	
	@ApiModelProperty(name = "id" , value = "编号")
	private Long id;
    
	@ApiModelProperty(name = "title" , value = "模块标题")
	private String title;
    
	@ApiModelProperty(name = "dropdown_int" , value = "下拉列表数字")
	private Integer dropdown_int;
    
	@ApiModelProperty(name = "dropdown_char" , value = "下拉列表字符")
	private String dropdown_char;
    
	@ApiModelProperty(name = "dropdown_mult" , value = "下拉列表多选")
	private String dropdown_mult;
    
	@ApiModelProperty(name = "image_single" , value = "图片上传单")
	private String image_single;
    
	@ApiModelProperty(name = "image_multi" , value = "图片上传多")
	private String image_multi;
    
	@ApiModelProperty(name = "file_single" , value = "文件上传单")
	private String file_single;
    
	@ApiModelProperty(name = "file_multi" , value = "文件上传多")
	private String file_multi;
    
	@ApiModelProperty(name = "tiny_editor" , value = "TINY富文本")
	private String tiny_editor;
    
	@ApiModelProperty(name = "mark_editor" , value = "MARK富文本")
	private String mark_editor;
    
	@ApiModelProperty(name = "wang_editor" , value = "WANG富文本")
	private String wang_editor;
    
	@ApiModelProperty(name = "keyvalue_pair" , value = "键值对")
	private String keyvalue_pair;
    
	@ApiModelProperty(name = "address" , value = "省市联动")
	private String address;
    
	@ApiModelProperty(name = "status" , value = "操作状态（0正常 1异常）")
	private Integer status;
    
	@ApiModelProperty(name = "tag_label" , value = "JSON数组")
	private String tag_label;
    
	@ApiModelProperty(name = "number_updown" , value = "计数器")
	private Double number_updown;
    
	@ApiModelProperty(name = "oper_time" , value = "操作时间")
	private Date oper_time;
    

}
