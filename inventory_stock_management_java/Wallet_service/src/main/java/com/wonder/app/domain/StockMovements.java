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
@TableName("sn_stock_movements")
@ApiModel(value = "sn_stock_movements", description = "Stock Movements")
public class StockMovements {

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(name = "id", value = "ID")
    private Long id;

    @TableField(value = "product_id")
    @ApiModelProperty(name = "product_id", value = "Product ID")
    private Long product_id;

    @TableField(value = "warehouse_id")
    @ApiModelProperty(name = "warehouse_id", value = "Warehouse ID")
    private Long warehouse_id;

    @TableField(value = "movement_type")
    @ApiModelProperty(name = "movement_type", value = "Movement Type (IN, OUT, ADJUSTMENT, TRANSFER_IN, TRANSFER_OUT)")
    private String movement_type;

    @TableField(value = "quantity_delta")
    @ApiModelProperty(name = "quantity_delta", value = "Quantity Delta")
    private BigDecimal quantity_delta;

    @TableField(value = "reference_code")
    @ApiModelProperty(name = "reference_code", value = "Reference Code")
    private String reference_code;

    @TableField(value = "note")
    @ApiModelProperty(name = "note", value = "Note")
    private String note;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @ApiModelProperty(name = "created_at", value = "Created At")
    private Date created_at;
}
