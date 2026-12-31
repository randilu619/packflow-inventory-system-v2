/**
 * @filename:SysUploadConfig 2022年1月27日
 * @project Wonder wallet Framework  V1.0
 * Copyright(c) 2020 LuZhongren Co. Ltd. 
 * All right reserved. 
 */
package com.wonder.admin.vo;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;
import java.io.Serializable;

/**   
 * @Description:TODO(上传参数配置实体类)
 * 
 * @version: V1.0
 * @author: LuZhongren
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class SysUploadConfigVo implements Serializable {

	private static final long serialVersionUID = 16441988814461L;
	
	@TableId(value = "id", type = IdType.AUTO)
	@ApiModelProperty(name = "id" , value = "")
	private Integer id;
    
	@ApiModelProperty(name = "title" , value = "配置名称")
	private String title;
    
	@ApiModelProperty(name = "uploadReplace" , value = "覆盖同名文件")
	private Integer uploadReplace;
    
	@ApiModelProperty(name = "thumbStatus" , value = "缩图开关")
	private Integer thumbStatus;
    
	@ApiModelProperty(name = "thumbWidth" , value = "缩放宽度")
	private String thumbWidth;
    
	@ApiModelProperty(name = "thumbHeight" , value = "缩放高度")
	private String thumbHeight;
    
	@ApiModelProperty(name = "thumbType" , value = "缩图方式")
	private Integer thumbType;
    

}
