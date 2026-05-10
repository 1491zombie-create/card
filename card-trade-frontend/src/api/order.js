import service from './axios'

// 创建订单
export const createOrder = (order) => {
  return service.post('/orders', order)
}

// 根据用户 ID 获取订单列表
export const getOrdersByUserId = (userId, page = 1, size = 10) => {
  return service.get(`/orders/user/${userId}`, { params: { page, size } })
}

// 根据卖家 ID 获取订单列表
export const getOrdersBySellerId = (sellerId, page = 1, size = 10) => {
  return service.get(`/orders/seller/${sellerId}`, { params: { page, size } })
}

// 根据 ID 获取订单详情
export const getOrderById = (id) => {
  return service.get(`/orders/${id}`).then(response => {
    // 后端已经返回了 {success, data, message} 的结构，直接返回即可
    return response.data
  }).catch(error => {
    console.error('获取订单详情失败', error)
    return {
      success: false,
      message: '获取订单详情失败'
    }
  })
}

// 支付订单
export const payOrder = (id) => {
  return service.put(`/orders/${id}/pay`)
}

// 发货
export const shipOrder = (id) => {
  return service.put(`/orders/${id}/ship`)
}

// 完成订单
export const finishOrder = (id) => {
  return service.put(`/orders/${id}/finish`)
}

// 取消订单
export const cancelOrder = (id) => {
  return service.put(`/orders/${id}/cancel`)
}

// 从购物车结算创建订单
export const checkout = (data) => {
  return service.post('/orders/checkout', data)
}
