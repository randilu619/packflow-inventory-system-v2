/**
 * @filename:Baseconfig 2022-2-22
 * Copyright(c) 2020 Wonder Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.request;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import com.wonder.common.constants.Constants;


/**   
 * @Description:TODO(基本配置检索条件实体类)
 * 
 * @version: 1.1.0
 * @author: Wonder
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class BaseconfigRequest implements Serializable {

	private static final long serialVersionUID = 55373475870697251L;
	
	@ApiModelProperty(value = "当前页")
	private int page=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int limit= (int) Constants.DEFAULT_LIMIT;
	
	@ApiModelProperty(name = "id" , value = "编号")
  	private Long id;	
 	
	@ApiModelProperty(name = "site_title" , value = "站点名称")
  	private String site_title;	
 	
	@ApiModelProperty(name = "keyword" , value = "站点关键词")
  	private String keyword;	
 	
	@ApiModelProperty(name = "description" , value = "站点描述")
  	private String description;	
 	
	@ApiModelProperty(name = "copyright" , value = "站点版权")
  	private String copyright;	
 	
	@ApiModelProperty(name = "filesize" , value = "上传配置")
  	private String filesize;	
 	
	@ApiModelProperty(name = "filetype" , value = "文件类型")
  	private String filetype;	
 	
	@ApiModelProperty(name = "water_status" , value = "水印状态")
  	private Integer water_status;	
 	
	@ApiModelProperty(name = "water_position" , value = "水印位置")
  	private Integer water_position;	
 	
	@ApiModelProperty(name = "domain" , value = "绑定域名")
  	private String domain;	
 	
	@ApiModelProperty(name = "ip_white" , value = "ip白名单")
  	private String ip_white;	
 	

}