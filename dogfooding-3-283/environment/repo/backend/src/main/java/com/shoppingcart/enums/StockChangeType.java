package com.shoppingcart.enums;

import lombok.Getter;

@Getter
public enum StockChangeType {
    ORDER_DEDUCT(1, "下单扣减"),
    CANCEL_RESTORE(2, "取消恢复"),
    MANUAL_ADJUST(3, "手动调整");

    private final int code;
    private final String description;

    StockChangeType(int code, String description) {
        this.code = code;
        this.description = description;
    }
}
