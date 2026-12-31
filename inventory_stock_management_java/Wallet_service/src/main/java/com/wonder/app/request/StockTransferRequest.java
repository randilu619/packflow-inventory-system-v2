package com.wonder.app.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class StockTransferRequest {

    @ApiModelProperty(value = "Product ID")
    private Long product_id;

    @ApiModelProperty(value = "From Warehouse ID (Source)")
    private Long from_warehouse_id;

    @ApiModelProperty(value = "To Warehouse ID (Destination)")
    private Long to_warehouse_id;

    @ApiModelProperty(value = "Transfer Quantity")
    private BigDecimal quantity;

    @ApiModelProperty(value = "Reference Code")
    private String reference_code;

    @ApiModelProperty(value = "Note")
    private String note;
}