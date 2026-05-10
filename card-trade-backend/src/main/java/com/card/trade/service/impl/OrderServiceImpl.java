package com.card.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.card.trade.entity.Order;
import com.card.trade.mapper.OrderMapper;
import com.card.trade.service.OrderService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<Order> getOrdersByUserId(Long userId, int page, int size) {
        Page<Order> orderPage = new Page<>(page, size);
        return baseMapper.selectPage(orderPage, new QueryWrapper<Order>().eq("user_id", userId));
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<Order> getOrdersBySellerId(Long sellerId, int page, int size) {
        Page<Order> orderPage = new Page<>(page, size);
        return baseMapper.selectPage(orderPage, new QueryWrapper<Order>().eq("seller_id", sellerId));
    }

    @Override
    public Order createOrder(Order order) {
        order.setStatus("pending");
        order.setCreateTime(new Date());
        save(order);
        return order;
    }

    @Override
    public boolean payOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null || !"pending".equals(order.getStatus())) {
            return false;
        }
        order.setStatus("paid");
        order.setPayTime(new Date());
        return updateById(order);
    }

    @Override
    public boolean shipOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null || !"paid".equals(order.getStatus())) {
            return false;
        }
        order.setStatus("shipped");
        order.setShipTime(new Date());
        return updateById(order);
    }

    @Override
    public boolean finishOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null || !"shipped".equals(order.getStatus())) {
            return false;
        }
        order.setStatus("completed");
        order.setFinishTime(new Date());
        return updateById(order);
    }

    @Override
    public boolean cancelOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null || !"pending".equals(order.getStatus())) {
            return false;
        }
        order.setStatus("cancelled");
        return updateById(order);
    }
}
