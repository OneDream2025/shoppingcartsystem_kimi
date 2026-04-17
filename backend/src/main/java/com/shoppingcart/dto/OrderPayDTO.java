package com.shoppingcart.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class OrderPayDTO {

    @NotNull(message = "订单号不能为空")
    private String orderNo;

    @NotNull(message = "支付方式不能为空")
    private Integer payType;
}
