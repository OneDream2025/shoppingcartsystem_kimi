package com.shoppingcart.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class CartDTO {

    private Long id;
    private Long productId;
    private String productName;
    private String productImage;
    private BigDecimal productPrice;
    private Integer quantity;
    private Integer selected;
    private Map<String, String> specifications;
    private Integer stock;
    private BigDecimal totalPrice;
}
