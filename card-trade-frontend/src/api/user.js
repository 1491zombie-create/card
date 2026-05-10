import service from './axios'

// 用户注册
export const register = (user) => {
  return service.post('/users/register', user)
}

// 用户登录
export const login = (username, password) => {
  return service.post('/users/login', { username, password })
}

// 根据 ID 获取用户信息
export const getUserById = (id) => {
  return service.get(`/users/${id}`)
}

// 更新用户信息
export const updateUser = (id, user) => {
  return service.put(`/users/${id}`, user)
}
