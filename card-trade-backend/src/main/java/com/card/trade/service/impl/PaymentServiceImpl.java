package com.card.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.card.trade.entity.Payment;
import com.card.trade.mapper.PaymentMapper;
import com.card.trade.service.PaymentService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentMapper, Payment> implements PaymentService {

    @Override
    public Payment createPayment(Payment payment) {
        payment.setStatus("pending");
        payment.setCreateTime(new Date());
        save(payment);
        return payment;
    }

    @Override
    public Payment getPaymentByOrderId(Long orderId) {
        return baseMapper.selectOne(new QueryWrapper<Payment>().eq("order_id", orderId));
    }

    @Override
    public Payment getByTransactionId(String transactionId) {
        return baseMapper.selectOne(new QueryWrapper<Payment>().eq("transaction_id", transactionId));
    }

    @Override
    public boolean updatePaymentStatus(Long paymentId, String status) {
        Payment payment = getById(paymentId);
        if (payment == null) {
            return false;
        }
        payment.setStatus(status);
        return updateById(payment);
    }

    @Override
    public boolean updatePaymentTransactionId(Long paymentId, String transactionId) {
        Payment payment = getById(paymentId);
        if (payment == null) {
            return false;
        }
        payment.setTransactionId(transactionId);
        return updateById(payment);
    }
}
