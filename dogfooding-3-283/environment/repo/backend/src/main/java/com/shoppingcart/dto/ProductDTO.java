package com.shoppingcart.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductDTO {

    private Long id;
    private String name;
    private String description;
    private String mainImage;
    private List<String> images;
    private Long categoryId;
    private String categoryName;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer sales;
    private List<SpecificationDTO> specifications;
    private Integer status;

    @Data
    public static class SpecificationDTO {
        private String name;
        private List<String> options;
    }
}
