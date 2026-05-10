import { defineStore } from 'pinia'
import * as userApi from '../api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,
    token: localStorage.getItem('token') || '',
    loading: false,
    error: ''
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    currentUser: (state) => state.user
  },
  actions: {
    // 注册
    async register(userData) {
      this.loading = true
      this.error = ''
      try {
        const res = await userApi.register(userData)
        if (res.success) {
          return res
        } else {
          this.error = res.message
          return res
        }
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 登录
    async login(username, password) {
      this.loading = true
      this.error = ''
      try {
        const res = await userApi.login(username, password)
        if (res.success) {
          this.user = res.user
          // 假设后端返回了 token
          // this.token = res.token
          // localStorage.setItem('token', res.token)
          return res
        } else {
          this.error = res.message
          return res
        }
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 登出
    logout() {
      this.user = null
      this.token = ''
      localStorage.removeItem('token')
    },
    // 获取用户信息
    async getUserInfo(id) {
      this.loading = true
      this.error = ''
      try {
        const res = await userApi.getUserById(id)
        this.user = res
        return res
      } catch (error) {
        this.error = error.message
        return null
      } finally {
        this.loading = false
      }
    },
    // 更新用户信息
    async updateUser(id, userData) {
      this.loading = true
      this.error = ''
      try {
        const res = await userApi.updateUser(id, userData)
        if (res.success) {
          this.user = { ...this.user, ...userData }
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
