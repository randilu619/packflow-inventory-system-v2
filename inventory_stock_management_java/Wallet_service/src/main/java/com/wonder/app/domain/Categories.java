package com.wonder.app.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sn_categories")
@ApiModel(value = "sn_categories", description = "")
public class Categories {

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(name = "id", value = "编号")
    private Long id;

    @TableField(value = "name")
    @ApiModelProperty(name = "name", value = "参数名称")
    private String name;

    @TableField(value = "description")
    @ApiModelProperty(name = "description", value = "模块")
    private String description;

    @TableField(value = "image_url")
    @ApiModelProperty(name = "image_url", value = "图片链接")
    private String image_url;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @ApiModelProperty(name = "created_at", value = "创建时间")
    private Date created_at;

    @TableField(value = "updated_at", fill = FieldFill.UPDATE)
    @ApiModelProperty(name = "updated_at", value = "更新时间")
    private Date updated_at;
}