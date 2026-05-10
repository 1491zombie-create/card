import service from './axios'

// 创建评价
export const createReview = (review) => {
  return service.post('/reviews', review)
}

// 根据用户 ID 获取评价列表
export const getReviewsByUserId = (userId, page = 1, size = 10) => {
  return service.get(`/reviews/user/${userId}`, { params: { page, size } })
}

// 根据被评价用户 ID 获取评价列表
export const getReviewsByTargetUserId = (targetUserId, page = 1, size = 10) => {
  return service.get(`/reviews/target/${targetUserId}`, { params: { page, size } })
}

// 根据订单 ID 获取评价
export const getReviewByOrderId = (orderId) => {
  return service.get(`/reviews/order/${orderId}`)
}
