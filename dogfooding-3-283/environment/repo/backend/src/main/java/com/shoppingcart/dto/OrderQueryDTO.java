package com.shoppingcart.dto;

import lombok.Data;

@Data
public class OrderQueryDTO {

    private Integer status;
    private Long current = 1L;
    private Long size = 10L;
}
