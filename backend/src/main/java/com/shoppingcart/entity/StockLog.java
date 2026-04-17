package com.shoppingcart.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stock_log")
public class StockLog extends BaseEntity {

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
