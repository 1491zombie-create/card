import service from './axios'
import axios from 'axios'

// 获取用户信息
export const getUserById = (id) => {
  return service.get(`/users/${id}`)
}

// 根据名称获取所有同名商品（C2C模式：同一商品可由多个卖家出售）
export const getCardsByName = (name) => {
  return service.get(`/cards/name/${encodeURIComponent(name)}`)
}

// 发布卡牌
export const publishCard = (card) => {
  return service.post('/cards', card)
}

// 获取卡牌列表
export const getCards = (page = 1, size = 10) => {
  return service.get('/cards', { params: { page, size } })
}

// 根据分类获取卡牌
export const getCardsByCategory = (category, page = 1, size = 10) => {
  return service.get(`/cards/category/${category}`, { params: { page, size } })
}

// 搜索卡牌（支持关键词和分类筛选）
export const searchCards = (keyword = '', category = '', page = 1, size = 10) => {
  return service.get('/cards/search', { params: { keyword, category, page, size } })
}

// 根据 ID 获取卡牌详情
export const getCardById = (id) => {
  return service.get(`/cards/${id}`)
}

// 更新卡牌信息
export const updateCard = (id, card) => {
  return service.put(`/cards/${id}`, card)
}

// 下架卡牌
export const offShelf = (id) => {
  return service.put(`/cards/${id}/off-shelf`)
}

// 上架卡牌
export const onShelf = (id) => {
  return service.put(`/cards/${id}/on-shelf`)
}

// 根据用户ID获取商品列表（卖家视角）
export const getCardsByUserId = (userId, page = 1, size = 10) => {
  return service.get(`/cards/user/${userId}`, { params: { page, size } })
}

// 更新商品状态
export const updateCardStatus = (id, status) => {
  return service.put(`/cards/${id}/status`, { status })
}

// 删除商品
export const deleteCard = (id) => {
  return service.delete(`/cards/${id}`)
}

// 根据卖家ID获取已上架商品（支持分类筛选）
export const getCardsBySellerId = (sellerId, category = '', page = 1, size = 10) => {
  return service.get(`/cards/seller/${sellerId}`, { params: { category, page, size } })
}
