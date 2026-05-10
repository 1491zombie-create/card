package com.card.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.card.trade.entity.Payment;

public interface PaymentService extends IService<Payment> {
    Payment createPayment(Payment payment);
    Payment getPaymentByOrderId(Long orderId);
    Payment getByTransactionId(String transactionId);
    boolean updatePaymentStatus(Long paymentId, String status);
    boolean updatePaymentTransactionId(Long paymentId, String transactionId);
}
