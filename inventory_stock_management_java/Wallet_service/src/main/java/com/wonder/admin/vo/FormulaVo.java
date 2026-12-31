/**
 * @filename:Formula 2022-3-5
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
 * @Description:TODO(编号管理实体类)
 * 
 * @author: Wonder
 * 
 */
@Data
@ApiModel(value="编号管理对象", description="编号管理表")
public class FormulaVo implements Serializable {

	private static final long serialVersionUID = 6436926669075085L;
	
	@ApiModelProperty(name = "formula_id" , value = "编号")
	private String formula_id;
    
	@ApiModelProperty(name = "template" , value = "模板")
	private String template;
    
	@ApiModelProperty(name = "lastvalue" , value = "最新值")
	private String lastvalue;
    
	@ApiModelProperty(name = "lastdate" , value = "更新时间")
	private Date lastdate;
    
	@ApiModelProperty(name = "create_by" , value = "创建人")
	private Long create_by;
    
	@ApiModelProperty(name = "create_time" , value = "创建时间")
	private Date create_time;
    
	@ApiModelProperty(name = "update_by" , value = "更新人")
	private Long update_by;
    
	@ApiModelProperty(name = "update_time" , value = "更新时间")
	private Date update_time;
    
	@ApiModelProperty(name = "remark" , value = "备注")
	private String remark;
    

}
