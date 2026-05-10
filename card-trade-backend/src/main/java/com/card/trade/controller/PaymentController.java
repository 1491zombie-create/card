package com.card.trade.controller;

import com.card.trade.entity.Order;
import com.card.trade.entity.Payment;
import com.card.trade.service.OrderService;
import com.card.trade.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private OrderService orderService;

    /**
     * 创建支付记录
     */
    @PostMapping
    public Map<String, Object> createPayment(@RequestBody Payment payment) {
        Payment createdPayment = paymentService.createPayment(payment);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", createdPayment);
        result.put("message", "支付记录创建成功");
        return result;
    }

    /**
     * 根据订单ID获取支付记录
     */
    @GetMapping("/order/{orderId}")
    public Map<String, Object> getPaymentByOrderId(@PathVariable Long orderId) {
        Payment payment = paymentService.getPaymentByOrderId(orderId);
        Map<String, Object> result = new HashMap<>();
        if (payment != null) {
            result.put("success", true);
            result.put("data", payment);
        } else {
            result.put("success", false);
            result.put("message", "未找到支付记录");
        }
        return result;
    }

    /**
     * 更新支付状态
     */
    @PutMapping("/{id}/status")
    public Map<String, Object> updatePaymentStatus(@PathVariable Long id, @RequestParam String status) {
        boolean success = paymentService.updatePaymentStatus(id, status);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "支付状态更新成功" : "支付状态更新失败");
        return result;
    }

    /**
     * 更新交易单号
     */
    @PutMapping("/{id}/transaction")
    public Map<String, Object> updatePaymentTransactionId(@PathVariable Long id, @RequestParam String transactionId) {
        boolean success = paymentService.updatePaymentTransactionId(id, transactionId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "交易单号更新成功" : "交易单号更新失败");
        return result;
    }

    /**
     * 发起支付（模拟支付）
     */
    @PostMapping("/pay")
    public Map<String, Object> pay(@RequestBody Map<String, Object> request) {
        Long orderId = Long.parseLong(request.get("orderId").toString());
        String paymentMethod = request.get("paymentMethod") != null ? request.get("paymentMethod").toString() : "alipay";
        
        try {
            // 获取订单信息
            Order order = orderService.getById(orderId);
            if (order == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "订单不存在");
                return result;
            }
            
            if (!"pending".equals(order.getStatus())) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "订单状态不允许支付");
                return result;
            }
            
            // 创建支付记录
            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setAmount(order.getTotalAmount());
            payment.setPaymentMethod(paymentMethod);
            payment.setStatus("pending");
            payment.setCreateTime(new Date());
            
            // 生成模拟交易单号
            String transactionId = "TXN" + System.currentTimeMillis() + (int)(Math.random() * 10000);
            payment.setTransactionId(transactionId);
            
            Payment createdPayment = paymentService.createPayment(payment);
            
            // 模拟支付成功（实际业务中这里会调用第三方支付接口）
            Thread.sleep(1000); // 模拟支付处理时间
            
            // 更新支付状态为成功
            paymentService.updatePaymentStatus(createdPayment.getId(), "success");
            
            // 更新订单状态为已支付
            orderService.payOrder(orderId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", createdPayment);
            result.put("message", "支付成功");
            result.put("transactionId", transactionId);
            return result;
            
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "支付失败: " + e.getMessage());
            return result;
        }
    }

    /**
     * 支付回调（模拟）
     */
    @PostMapping("/callback")
    public Map<String, Object> callback(@RequestBody Map<String, Object> request) {
        String transactionId = request.get("transactionId") != null ? request.get("transactionId").toString() : "";
        String status = request.get("status") != null ? request.get("status").toString() : "";
        
        try {
            Payment payment = paymentService.getByTransactionId(transactionId);
            if (payment == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "未找到支付记录");
                return result;
            }
            
            if ("success".equals(status)) {
                paymentService.updatePaymentStatus(payment.getId(), "success");
                orderService.payOrder(payment.getOrderId());
            } else {
                paymentService.updatePaymentStatus(payment.getId(), "failed");
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "回调处理成功");
            return result;
            
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "回调处理失败: " + e.getMessage());
            return result;
        }
    }
}
