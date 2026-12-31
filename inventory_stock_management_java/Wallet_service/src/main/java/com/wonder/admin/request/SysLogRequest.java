/**
 * @filename:SysLog 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.request;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;
import java.io.Serializable;
import com.wonder.common.constants.Constants;

/**   
 * @Description:TODO(操作日志管理检索条件实体类)
 * 
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class SysLogRequest implements Serializable {

	private static final long serialVersionUID = 16434351663421L;
	
	@ApiModelProperty(value = "当前页")
	private int pageNum=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int pageSize= (int) Constants.DEFAULT_LIMIT;
	

	@ApiModelProperty(name = "id" , value = "编号")
	private Integer id;

	@ApiModelProperty(name = "application_name" , value = "应用名称")
	private String application_name;

	@ApiModelProperty(name = "username" , value = "操作用户")
	private String username;

	@ApiModelProperty(name = "url" , value = "请求url")
	private String url;

	@ApiModelProperty(name = "ip" , value = "ip")
	private String ip;

	@ApiModelProperty(name = "useragent" , value = "useragent")
	private String useragent;

	@ApiModelProperty(name = "content" , value = "请求内容")
	private String content;

	@ApiModelProperty(name = "errmsg" , value = "异常信息")
	private String errmsg;


	@ApiModelProperty(name = "type" , value = "类型")
	private Integer type;

	@ApiModelProperty(name = "times" , value = "日期")
	private Integer times;

}