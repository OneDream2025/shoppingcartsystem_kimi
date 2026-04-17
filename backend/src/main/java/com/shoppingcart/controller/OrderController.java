package com.shoppingcart.controller;

import com.shoppingcart.dto.*;
import com.shoppingcart.service.OrderService;
import com.shoppingcart.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/order")
@Validated
public class OrderController {

    @Autowired
    private OrderService orderService;

    private static final Long CURRENT_USER_ID = 1L;

    @PostMapping("/create")
    public Result<String> create(@Valid @RequestBody OrderCreateDTO createDTO) {
        String orderNo = orderService.createOrder(CURRENT_USER_ID, createDTO);
        return Result.success(orderNo);
    }

    @PostMapping("/pay")
    public Result<Void> pay(@Valid @RequestBody OrderPayDTO payDTO) {
        orderService.payOrder(CURRENT_USER_ID, payDTO);
        return Result.success();
    }

    @PostMapping("/cancel/{orderNo}")
    public Result<Void> cancel(@PathVariable String orderNo, @RequestBody OrderCancelDTO cancelDTO) {
        orderService.cancelOrder(CURRENT_USER_ID, orderNo, cancelDTO);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<PageDTO<OrderDTO>> list(OrderQueryDTO queryDTO) {
        return Result.success(orderService.getOrderPage(CURRENT_USER_ID, queryDTO));
    }

    @GetMapping("/detail/{orderNo}")
    public Result<OrderDTO> detail(@PathVariable String orderNo) {
        return Result.success(orderService.getOrderDetail(CURRENT_USER_ID, orderNo));
    }
}
