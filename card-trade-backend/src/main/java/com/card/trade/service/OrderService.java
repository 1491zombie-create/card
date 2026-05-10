package com.card.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.card.trade.entity.Order;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface OrderService extends IService<Order> {
    IPage<Order> getOrdersByUserId(Long userId, int page, int size);
    IPage<Order> getOrdersBySellerId(Long sellerId, int page, int size);
    Order createOrder(Order order);
    boolean payOrder(Long orderId);
    boolean shipOrder(Long orderId);
    boolean finishOrder(Long orderId);
    boolean cancelOrder(Long orderId);
}
