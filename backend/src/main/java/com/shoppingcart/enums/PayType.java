package com.shoppingcart.enums;

import lombok.Getter;

@Getter
public enum PayType {
    ALIPAY(1, "支付宝"),
    WECHAT(2, "微信支付"),
    BANK_CARD(3, "银行卡");

    private final int code;
    private final String description;

    PayType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static PayType getByCode(int code) {
        for (PayType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}
