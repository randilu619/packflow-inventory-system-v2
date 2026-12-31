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
@TableName("sn_warehouses")
@ApiModel(value = "sn_warehouses", description = "Warehouses")
public class Warehouses {

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(name = "id", value = "ID")
    private Long id;

    @TableField(value = "code")
    @ApiModelProperty(name = "code", value = "Warehouse Code")
    private String code;

    @TableField(value = "name")
    @ApiModelProperty(name = "name", value = "Warehouse Name")
    private String name;

    @TableField(value = "location")
    @ApiModelProperty(name = "location", value = "Location")
    private String location;

    @TableField(value = "status")
    @ApiModelProperty(name = "status", value = "Status")
    private Integer status;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @ApiModelProperty(name = "created_at", value = "Created At")
    private Date created_at;

    @TableField(value = "updated_at", fill = FieldFill.UPDATE)
    @ApiModelProperty(name = "updated_at", value = "Updated At")
    private Date updated_at;
}
