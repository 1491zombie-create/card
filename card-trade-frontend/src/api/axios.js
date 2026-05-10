import axios from 'axios'

// 创建 axios 实例
const service = axios.create({
  baseURL: '/api', // 基础 URL，对应 vite.config.js 中的代理配置
  timeout: 10000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 从 localStorage 中获取 token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    // 如果响应为空，返回空对象
    if (!res) {
      console.warn('响应数据为空')
      return res
    }
    // 如果是直接返回的对象（如 getCardById），直接返回
    if (typeof res === 'object' && res !== null && !('success' in res)) {
      return res
    }
    // 否则检查 success 字段
    if (res.success) {
      return res
    } else {
      const errorMsg = res.message || res.msg || '请求失败'
      console.error('响应错误:', errorMsg)
      return Promise.reject(new Error(errorMsg))
    }
  },
  error => {
    const errorMsg = error.response?.data?.message || error.response?.data?.msg || error.message || '请求失败'
    console.error('响应错误:', errorMsg)
    return Promise.reject(new Error(errorMsg))
  }
)

export default service
