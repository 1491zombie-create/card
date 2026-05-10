package com.card.trade.controller;

import com.card.trade.entity.Cart;
import com.card.trade.entity.Card;
import com.card.trade.entity.Order;
import com.card.trade.service.CartService;
import com.card.trade.service.CardService;
import com.card.trade.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartService cartService;

    @Autowired
    private CardService cardService;

    @PostMapping
    public Map<String, Object> createOrder(@RequestBody Order order) {
        Order createdOrder = orderService.createOrder(order);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", createdOrder);
        result.put("message", "订单创建成功");
        return result;
    }

    @GetMapping("/user/{userId}")
    public Map<String, Object> getOrdersByUserId(@PathVariable Long userId, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        com.baomidou.mybatisplus.core.metadata.IPage<Order> orders = orderService.getOrdersByUserId(userId, page, size);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", orders);
        return result;
    }

    @GetMapping("/seller/{sellerId}")
    public Map<String, Object> getOrdersBySellerId(@PathVariable Long sellerId, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        com.baomidou.mybatisplus.core.metadata.IPage<Order> orders = orderService.getOrdersBySellerId(sellerId, page, size);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", orders);
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getOrderById(@PathVariable Long id) {
        Order order = orderService.getById(id);
        Map<String, Object> result = new HashMap<>();
        if (order != null) {
            result.put("success", true);
            result.put("data", order);
        } else {
            result.put("success", false);
            result.put("message", "订单不存在");
        }
        return result;
    }

    @PutMapping("/{id}/pay")
    public Map<String, Object> payOrder(@PathVariable Long id) {
        boolean success = orderService.payOrder(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "支付成功" : "支付失败");
        return result;
    }

    @PutMapping("/{id}/ship")
    public Map<String, Object> shipOrder(@PathVariable Long id) {
        boolean success = orderService.shipOrder(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "发货成功" : "发货失败");
        return result;
    }

    @PutMapping("/{id}/finish")
    public Map<String, Object> finishOrder(@PathVariable Long id) {
        boolean success = orderService.finishOrder(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "订单完成" : "订单完成失败");
        return result;
    }

    @PutMapping("/{id}/cancel")
    public Map<String, Object> cancelOrder(@PathVariable Long id) {
        boolean success = orderService.cancelOrder(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "订单取消成功" : "订单取消失败");
        return result;
    }

    /**
     * 从购物车结算创建订单
     */
    @PostMapping("/checkout")
    public Map<String, Object> checkout(@RequestBody Map<String, Object> request) {
        Long userId = Long.parseLong(request.get("userId").toString());
        
        try {
            // 获取购物车列表
            List<Cart> cartItems = cartService.getCartByUserId(userId);
            
            if (cartItems == null || cartItems.isEmpty()) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "购物车为空");
                return result;
            }
            
            // 计算总金额
            BigDecimal totalAmount = BigDecimal.ZERO;
            for (Cart cart : cartItems) {
                BigDecimal itemTotal = cart.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
                totalAmount = totalAmount.add(itemTotal);
            }
            
            // 创建订单（这里简化处理，将购物车所有商品合并为一个订单）
            // 实际业务中可能需要按卖家拆分订单
            Order order = new Order();
            order.setUserId(userId);
            order.setBuyerId(userId);
            
            // 获取第一个商品的卡牌信息以获取卖家ID
            Long firstCardId = cartItems.get(0).getCardId();
            Card card = cardService.getById(firstCardId);
            if (card != null) {
                order.setSellerId(card.getUserId()); // 使用卡牌的卖家ID
            } else {
                // 如果找不到卡牌，使用默认值
                order.setSellerId(1L);
            }
            
            order.setCardId(firstCardId); // 记录商品ID
            order.setTotalAmount(totalAmount);
            order.setStatus("pending");
            
            Order createdOrder = orderService.createOrder(order);
            
            // 清空购物车
            cartService.clearCart(userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", createdOrder);
            result.put("message", "结算成功");
            return result;
            
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "结算失败: " + e.getMessage());
            return result;
        }
    }
}
