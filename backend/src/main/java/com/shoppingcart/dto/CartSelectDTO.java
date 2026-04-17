package com.shoppingcart.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CartSelectDTO {

    @NotNull(message = "购物车ID不能为空")
    private Long cartId;

    @NotNull(message = "选中状态不能为空")
    private Integer selected;
}
