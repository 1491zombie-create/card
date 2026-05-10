import { defineStore } from 'pinia'
import * as orderApi from '../api/order'

export const useOrderStore = defineStore('order', {
  state: () => ({
    orders: [],
    order: null,
    total: 0,
    loading: false,
    error: ''
  }),
  getters: {
    orderList: (state) => state.orders,
    currentOrder: (state) => state.order,
    totalOrders: (state) => state.total
  },
  actions: {
    // 创建订单
    async createOrder(orderData) {
      this.loading = true
      this.error = ''
      try {
        const res = await orderApi.createOrder(orderData)
        if (res.success) {
          this.order = res.data
        }
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 获取用户订单列表
    async getOrdersByUserId(userId, page = 1, size = 10) {
      this.loading = true
      this.error = ''
      try {
        const res = await orderApi.getOrdersByUserId(userId, page, size)
        if (res.success) {
          this.orders = res.data.records
          this.total = res.data.total
        }
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 获取卖家订单列表
    async getOrdersBySellerId(sellerId, page = 1, size = 10) {
      this.loading = true
      this.error = ''
      try {
        const res = await orderApi.getOrdersBySellerId(sellerId, page, size)
        if (res.success) {
          this.orders = res.data.records
          this.total = res.data.total
        }
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 获取订单详情
    async getOrderById(id) {
      this.loading = true
      this.error = ''
      try {
        const res = await orderApi.getOrderById(id)
        this.order = res
        return res
      } catch (error) {
        this.error = error.message
        return null
      } finally {
        this.loading = false
      }
    },
    // 支付订单
    async payOrder(id) {
      this.loading = true
      this.error = ''
      try {
        const res = await orderApi.payOrder(id)
        if (res.success && this.order && this.order.id === id) {
          this.order.status = 'paid'
        }
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 发货
    async shipOrder(id) {
      this.loading = true
      this.error = ''
      try {
        const res = await orderApi.shipOrder(id)
        if (res.success && this.order && this.order.id === id) {
          this.order.status = 'shipped'
        }
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 完成订单
    async finishOrder(id) {
      this.loading = true
      this.error = ''
      try {
        const res = await orderApi.finishOrder(id)
        if (res.success && this.order && this.order.id === id) {
          this.order.status = 'completed'
        }
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 取消订单
    async cancelOrder(id) {
      this.loading = true
      this.error = ''
      try {
        const res = await orderApi.cancelOrder(id)
        if (res.success && this.order && this.order.id === id) {
          this.order.status = 'cancelled'
        }
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    }
  }
})
