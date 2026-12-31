/**
 * @filename:Test 2022-9-21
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
 * @Description:TODO(测试模块检索条件实体类)
 * 
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class TestRequest implements Serializable {

	private static final long serialVersionUID = 16637249532270231L;
	
	@ApiModelProperty(value = "当前页")
	private int page=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int limit= (int) Constants.DEFAULT_LIMIT;
	
	@ApiModelProperty(value = "排序列名")
	private String sort;
	
	@ApiModelProperty(value = "排序方式")
	private String order;
	
	@ApiModelProperty(name = "title" , value = "模块标题")
  	private String title;	
 	
	@ApiModelProperty(name = "oper_time" , value = "操作时间")
  	private Date[] oper_time;
 	

}