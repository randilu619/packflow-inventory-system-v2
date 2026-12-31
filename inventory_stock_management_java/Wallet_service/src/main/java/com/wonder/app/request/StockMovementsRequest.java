package com.wonder.app.request;

import com.wonder.common.constants.Constants;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class StockMovementsRequest {

    @ApiModelProperty(value = "当前页")
    private int page = (int) Constants.DEFAULT_PAGE;

    @ApiModelProperty(value = "每页记录数")
    private int limit = (int) Constants.DEFAULT_LIMIT;

    @ApiModelProperty(name = "id", value = "编号")
    private Long id;

    @ApiModelProperty(name = "product_id", value = "商品ID")
    private Long product_id;

    @ApiModelProperty(name = "warehouse_id", value = "仓库ID")
    private Long warehouse_id;

    @ApiModelProperty(name = "movement_type", value = "移动类型")
    private String movement_type;

    @ApiModelProperty(name = "reference_code", value = "参考编号")
    private String reference_code;
}