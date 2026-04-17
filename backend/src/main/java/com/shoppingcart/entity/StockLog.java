package com.shoppingcart.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("stock_log")
public class StockLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productId;

    private Integer changeType;

    private Integer changeQuantity;

    private Integer beforeStock;

    private Integer afterStock;

    private String orderNo;

    private String remark;

    private LocalDateTime createTime;
}
