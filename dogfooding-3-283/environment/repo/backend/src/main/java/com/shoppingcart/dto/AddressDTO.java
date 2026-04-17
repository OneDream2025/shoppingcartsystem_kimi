package com.shoppingcart.dto;

import lombok.Data;

@Data
public class AddressDTO {

    private Long id;
    private String receiverName;
    private String receiverPhone;
    private String province;
    private String city;
    private String district;
    private String detailAddress;
    private String zipCode;
    private Integer isDefault;
    private String fullAddress;
}
