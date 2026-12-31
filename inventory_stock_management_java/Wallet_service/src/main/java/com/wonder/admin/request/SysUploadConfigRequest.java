/**
 * @filename:SysUploadConfig 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.request;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import java.io.Serializable;
import com.wonder.common.constants.Constants;

/**   
 * @Description:TODO(上传参数配置检索条件实体类)
 * 
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class SysUploadConfigRequest implements Serializable {

	private static final long serialVersionUID = 16441988814501L;
	
	@ApiModelProperty(value = "当前页")
	private int page=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int limit= (int) Constants.DEFAULT_LIMIT;
	
	@ApiModelProperty(name = "upload_replace" , value = "覆盖同名文件")
	private Integer upload_replace;

	@ApiModelProperty(name = "thumb_status" , value = "缩图开关")
	private Integer thumb_status;

	@ApiModelProperty(name = "thumb_type" , value = "缩图方式")
	private Integer thumb_type;

}