package com.shoppingcart.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shoppingcart.dto.*;
import com.shoppingcart.entity.*;
import com.shoppingcart.enums.OrderStatus;
import com.shoppingcart.enums.PayType;
import com.shoppingcart.enums.StockChangeType;
import com.shoppingcart.exception.BusinessException;
import com.shoppingcart.repository.*;
import com.shoppingcart.utils.SnowflakeIdGenerator;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockLogRepository stockLogRepository;

    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;

    @Transactional
    public String createOrder(Long userId, OrderCreateDTO createDTO) {
        List<Cart> selectedCarts = cartService.getSelectedCartItems(userId);
        if (selectedCarts.isEmpty()) {
            throw new BusinessException("购物车中没有选中的商品");
        }

        Address address = addressRepository.selectById(createDTO.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }

        String orderNo = snowflakeIdGenerator.generateOrderNo();

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Cart cart : selectedCarts) {
            Product product = productRepository.selectById(cart.getProductId());
            if (product == null || product.getStatus() == 0) {
                throw new BusinessException("商品不存在或已下架");
            }
            if (cart.getQuantity() > product.getStock()) {
                throw new BusinessException("商品【" + product.getName() + "】库存不足");
            }
            totalAmount = totalAmount.add(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
        }

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatus.PENDING_PAYMENT.getCode());
        order.setAutoCancelTime(LocalDateTime.now().plusMinutes(30));
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        order.setRemark(createDTO.getRemark());
        orderRepository.insert(order);

        for (Cart cart : selectedCarts) {
            Product product = productRepository.selectById(cart.getProductId());
            
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setOrderNo(orderNo);
            orderItem.setProductId(cart.getProductId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getMainImage());
            orderItem.setProductPrice(product.getPrice());
            orderItem.setQuantity(cart.getQuantity());
            orderItem.setTotalAmount(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            orderItem.setSpecifications(cart.getSpecifications());
            orderItem.setCreateTime(LocalDateTime.now());
            orderItemRepository.insert(orderItem);

            int result = productRepository.deductStock(cart.getProductId(), cart.getQuantity());
            if (result == 0) {
                throw new BusinessException("商品【" + product.getName() + "】库存不足");
            }

            StockLog stockLog = new StockLog();
            stockLog.setProductId(cart.getProductId());
            stockLog.setChangeType(StockChangeType.ORDER_DEDUCT.getCode());
            stockLog.setChangeQuantity(-cart.getQuantity());
            stockLog.setBeforeStock(product.getStock());
            stockLog.setAfterStock(product.getStock() - cart.getQuantity());
            stockLog.setOrderNo(orderNo);
            stockLog.setRemark("下单扣减库存");
            stockLog.setCreateTime(LocalDateTime.now());
            stockLogRepository.insert(stockLog);
        }

        cartService.clearSelectedCartItems(userId);

        return orderNo;
    }

    @Transactional
    public void payOrder(Long userId, OrderPayDTO payDTO) {
        Order order = orderRepository.selectByOrderNo(payDTO.getOrderNo());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT.getCode()) {
            throw new BusinessException("订单状态不正确");
        }
        if (order.getAutoCancelTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("订单已过期");
        }

        orderRepository.payOrder(order.getId(), payDTO.getPayType());
    }

    @Transactional
    public void cancelOrder(Long userId, String orderNo, OrderCancelDTO cancelDTO) {
        Order order = orderRepository.selectByOrderNo(orderNo);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT.getCode()) {
            throw new BusinessException("只有待支付订单可以取消");
        }

        orderRepository.cancelOrder(order.getId(), cancelDTO.getReason());

        restoreStock(order);
    }

    @Transactional
    public void autoCancelExpiredOrders() {
        List<Order> expiredOrders = orderRepository.selectExpiredOrders(LocalDateTime.now());
        for (Order order : expiredOrders) {
            orderRepository.cancelOrder(order.getId(), "订单超时未支付，系统自动取消");
            restoreStock(order);
        }
    }

    private void restoreStock(Order order) {
        List<OrderItem> items = orderItemRepository.selectByOrderNo(order.getOrderNo());
        for (OrderItem item : items) {
            Product product = productRepository.selectById(item.getProductId());
            if (product != null) {
                productRepository.restoreStock(item.getProductId(), item.getQuantity());

                StockLog stockLog = new StockLog();
                stockLog.setProductId(item.getProductId());
                stockLog.setChangeType(StockChangeType.CANCEL_RESTORE.getCode());
                stockLog.setChangeQuantity(item.getQuantity());
                stockLog.setBeforeStock(product.getStock());
                stockLog.setAfterStock(product.getStock() + item.getQuantity());
                stockLog.setOrderNo(order.getOrderNo());
                stockLog.setRemark("取消订单恢复库存");
                stockLog.setCreateTime(LocalDateTime.now());
                stockLogRepository.insert(stockLog);
            }
        }
    }

    public PageDTO<OrderDTO> getOrderPage(Long userId, OrderQueryDTO queryDTO) {
        Page<Order> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order> wrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Order::getStatus, queryDTO.getStatus());
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = orderRepository.selectPage(page, wrapper);

        PageDTO<OrderDTO> result = new PageDTO<>();
        result.setCurrent(orderPage.getCurrent());
        result.setSize(orderPage.getSize());
        result.setTotal(orderPage.getTotal());
        result.setPages(orderPage.getPages());
        result.setRecords(orderPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));

        return result;
    }

    public OrderDTO getOrderDetail(Long userId, String orderNo) {
        Order order = orderRepository.selectByOrderNo(orderNo);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        return convertToDTO(order);
    }

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        BeanUtils.copyProperties(order, dto);
        
        OrderStatus status = OrderStatus.getByCode(order.getStatus());
        if (status != null) {
            dto.setStatusText(status.getDescription());
        }
        
        if (order.getPayType() != null) {
            PayType payType = PayType.getByCode(order.getPayType());
            if (payType != null) {
                dto.setPayTypeText(payType.getDescription());
            }
        }

        List<OrderItem> items = orderItemRepository.selectByOrderId(order.getId());
        dto.setItems(items.stream().map(this::convertItemToDTO).collect(Collectors.toList()));

        return dto;
    }

    private OrderItemDTO convertItemToDTO(OrderItem item) {
        OrderItemDTO dto = new OrderItemDTO();
        BeanUtils.copyProperties(item, dto);
        return dto;
    }
}
