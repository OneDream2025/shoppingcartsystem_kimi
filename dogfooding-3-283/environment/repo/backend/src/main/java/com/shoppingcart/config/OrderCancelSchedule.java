package com.shoppingcart.config;

import com.shoppingcart.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderCancelSchedule {

    @Autowired
    private OrderService orderService;

    @Scheduled(fixedRate = 60000)
    public void autoCancelExpiredOrders() {
        log.info("开始执行订单自动取消任务");
        orderService.autoCancelExpiredOrders();
        log.info("订单自动取消任务执行完成");
    }
}
