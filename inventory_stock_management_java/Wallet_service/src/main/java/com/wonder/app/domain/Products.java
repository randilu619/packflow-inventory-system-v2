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

import java.math.BigDecimal;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("sn_products")
@ApiModel(value = "sn_products", description = "Products")
public class Products {

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(name = "id", value = "ID")
    private Long id;

    @TableField(value = "sku")
    @ApiModelProperty(name = "sku", value = "SKU Code")
    private String sku;

    @TableField(value = "name")
    @ApiModelProperty(name = "name", value = "Product Name")
    private String name;

    @TableField(value = "description")
    @ApiModelProperty(name = "description", value = "Description")
    private String description;

    @TableField(value = "image_url")
    @ApiModelProperty(name = "image_url", value = "Image URL")
    private String image_url;

    @TableField(value = "category_id")
    @ApiModelProperty(name = "category_id", value = "Category ID")
    private Long category_id;

    @TableField(value = "unit_price")
    @ApiModelProperty(name = "unit_price", value = "Unit Price")
    private BigDecimal unit_price;

    @TableField(value = "reorder_level")
    @ApiModelProperty(name = "reorder_level", value = "Reorder Level")
    private Integer reorder_level;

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