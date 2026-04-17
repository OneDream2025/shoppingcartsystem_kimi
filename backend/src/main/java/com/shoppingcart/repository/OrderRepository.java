package com.shoppingcart.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shoppingcart.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderRepository extends BaseMapper<Order> {

    @Select("SELECT * FROM `order` WHERE order_no = #{orderNo}")
    Order selectByOrderNo(@Param("orderNo") String orderNo);

    @Select("SELECT * FROM `order` WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Order> selectByUserId(@Param("userId") Long userId);

    @Update("UPDATE `order` SET status = #{status}, update_time = NOW() WHERE id = #{orderId}")
    int updateStatus(@Param("orderId") Long orderId, @Param("status") Integer status);

    @Update("UPDATE `order` SET status = 5, cancel_time = NOW(), cancel_reason = #{reason}, update_time = NOW() WHERE id = #{orderId} AND status = 0")
    int cancelOrder(@Param("orderId") Long orderId, @Param("reason") String reason);

    @Update("UPDATE `order` SET status = 1, pay_type = #{payType}, pay_time = NOW(), update_time = NOW() WHERE id = #{orderId} AND status = 0")
    int payOrder(@Param("orderId") Long orderId, @Param("payType") Integer payType);

    @Select("SELECT * FROM `order` WHERE status = 0 AND auto_cancel_time <= #{now}")
    List<Order> selectExpiredOrders(@Param("now") LocalDateTime now);
}
