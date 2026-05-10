import service from './axios'

// 创建消息
export const createMessage = (message) => {
  return service.post('/messages', message)
}

// 根据接收者 ID 获取消息列表
export const getMessagesByReceiverId = (receiverId, page = 1, size = 10) => {
  return service.get(`/messages/receiver/${receiverId}`, { params: { page, size } })
}

// 标记消息为已读
export const markMessageAsRead = (id) => {
  return service.put(`/messages/${id}/read`)
}

// 获取未读消息数量
export const getUnreadMessageCount = (receiverId) => {
  return service.get(`/messages/unread/${receiverId}`)
}
