package com.wonder.app.request;

import com.wonder.common.constants.Constants;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class ProductsRequest {

    @ApiModelProperty(value = "当前页")
    private int page = (int) Constants.DEFAULT_PAGE;

    @ApiModelProperty(value = "每页记录数")
    private int limit = (int) Constants.DEFAULT_LIMIT;

    @ApiModelProperty(name = "id", value = "编号")
    private Long id;

    @ApiModelProperty(name = "name", value = "商品名称")
    private String name;

    @ApiModelProperty(name = "sku", value = "SKU编码")
    private String sku;

    @ApiModelProperty(name = "category_id", value = "分类编号")
    private Long category_id;
}