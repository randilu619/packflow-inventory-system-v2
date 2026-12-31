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
@TableName("sn_warehouse_stock")
@ApiModel(value = "sn_warehouse_stock", description = "Warehouse Stock")
public class WarehouseStock {

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(name = "id", value = "ID")
    private Long id;

    @TableField(value = "product_id")
    @ApiModelProperty(name = "product_id", value = "Product ID")
    private Long product_id;

    @TableField(value = "warehouse_id")
    @ApiModelProperty(name = "warehouse_id", value = "Warehouse ID")
    private Long warehouse_id;

    @TableField(value = "quantity")
    @ApiModelProperty(name = "quantity", value = "Quantity")
    private BigDecimal quantity;

    @TableField(value = "reserved_quantity")
    @ApiModelProperty(name = "reserved_quantity", value = "Reserved Quantity")
    private BigDecimal reserved_quantity;

    @TableField(value = "version")
    @ApiModelProperty(name = "version", value = "Version")
    private Long version;

    @TableField(value = "updated_at", fill = FieldFill.UPDATE)
    @ApiModelProperty(name = "updated_at", value = "Updated At")
    private Date updated_at;
}