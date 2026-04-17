package com.shoppingcart.dto;

import lombok.Data;

@Data
public class ProductQueryDTO {

    private String keyword;
    private Long categoryId;
    private Long current = 1L;
    private Long size = 12L;
}
