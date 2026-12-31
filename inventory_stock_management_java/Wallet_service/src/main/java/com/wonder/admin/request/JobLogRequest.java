/**
 * @filename:JobLog 2022-9-28
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.request;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.util.Date;
import com.wonder.common.constants.Constants;


/**   
 * @Description:TODO(任务日志检索条件实体类)
 * 
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class JobLogRequest implements Serializable {

	private static final long serialVersionUID = 16643351179941661L;
	
	@ApiModelProperty(value = "当前页")
	private int page=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int limit= (int) Constants.DEFAULT_LIMIT;
	
	@ApiModelProperty(value = "排序列名")
	private String sort;
	
	@ApiModelProperty(value = "排序方式")
	private String order;
	
	@ApiModelProperty(name = "id" , value = "编号")
  	private Long id;	
 	
	@ApiModelProperty(name = "job_name" , value = "任务名称")
  	private String job_name;	
 	
	@ApiModelProperty(name = "module" , value = "执行模块")
  	private String module;	
 	
	@ApiModelProperty(name = "status" , value = "执行状态")
  	private Integer status;	
 	
	@ApiModelProperty(name = "create_time" , value = "创建时间")
  	private Date[] create_time;
 	

}