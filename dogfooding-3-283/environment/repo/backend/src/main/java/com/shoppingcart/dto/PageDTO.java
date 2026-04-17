package com.shoppingcart.dto;

import lombok.Data;

import java.util.List;

@Data
public class PageDTO<T> {

    private Long current;
    private Long size;
    private Long total;
    private Long pages;
    private List<T> records;
}
