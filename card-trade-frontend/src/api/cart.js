import service from './axios'

// 添加商品到购物车
export const addToCart = (cartItem) => {
  return service.post('/cart', cartItem)
}

// 添加商品到购物车（别名）
export const addCartItem = addToCart

// 获取购物车列表
export const getCartList = (userId) => {
  return service.get(`/cart/user/${userId}`)
}

// 更新购物车商品数量
export const updateCartItem = (id, quantity) => {
  return service.put(`/cart/${id}`, { quantity })
}

// 删除购物车商品
export const deleteCartItem = (id) => {
  return service.delete(`/cart/${id}`)
}

// 清空购物车
export const clearCart = (userId) => {
  return service.delete(`/cart/user/${userId}`)
}