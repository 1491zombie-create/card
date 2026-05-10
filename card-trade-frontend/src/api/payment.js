import service from './axios'

// 创建支付记录
export const createPayment = (payment) => {
  return service.post('/payments', payment)
}

// 根据订单 ID 获取支付记录
export const getPaymentByOrderId = (orderId) => {
  return service.get(`/payments/order/${orderId}`)
}

// 更新支付状态
export const updatePaymentStatus = (id, status) => {
  return service.put(`/payments/${id}/status`, null, { params: { status } })
}

// 更新交易单号
export const updatePaymentTransactionId = (id, transactionId) => {
  return service.put(`/payments/${id}/transaction`, null, { params: { transactionId } })
}

// 发起支付
export const pay = (data) => {
  return service.post('/payments/pay', data)
}

// 支付回调
export const paymentCallback = (data) => {
  return service.post('/payments/callback', data)
}
