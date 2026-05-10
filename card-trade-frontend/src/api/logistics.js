import service from './axios'

// 创建物流记录
export const createLogistics = (logistics) => {
  return service.post('/logistics', logistics)
}

// 根据订单 ID 获取物流记录
export const getLogisticsByOrderId = (orderId) => {
  return service.get(`/logistics/order/${orderId}`)
}

// 更新物流状态
export const updateLogisticsStatus = (id, status) => {
  return service.put(`/logistics/${id}/status`, null, { params: { status } })
}

// 更新物流信息
export const updateLogisticsInfo = (id, logisticsCompany, trackingNumber) => {
  return service.put(`/logistics/${id}/info`, null, { params: { logisticsCompany, trackingNumber } })
}
