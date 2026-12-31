/**
 * @filename:SysMenu 2022年1月27日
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
 * @Description:TODO(菜单管理检索条件实体类)
 * 
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class SysMenuRequest implements Serializable {

	private static final long serialVersionUID = 16434349210201L;
	
	@ApiModelProperty(value = "当前页")
	private int page=(int) Constants.DEFAULT_PAGE;
	
	@ApiModelProperty(value = "每页记录数")
	private int limit= (int) Constants.DEFAULT_LIMIT;
	
	@ApiModelProperty(name = "app_id" , value = "所属模块")
	private Integer app_id;

	@ApiModelProperty(name = "menu_id" , value = "菜单ID")
	private Integer menu_id;

	@ApiModelProperty(name = "pid" , value = "父级id")
	private Integer pid;

}