package com.shoppingcart.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartSummaryDTO {

    private List<CartDTO> cartItems;
    private Integer totalCount;
    private Integer selectedCount;
    private BigDecimal totalAmount;
    private Boolean allSelected;
}
