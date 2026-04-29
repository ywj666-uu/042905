import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

request.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  (response) => {
    return response
  },
  (error) => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          const userStore = useUserStore()
          userStore.logout()
          ElMessage.error('登录已过期，请重新登录')
          break
        case 403:
          ElMessage.error('没有权限访问')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器错误')
          break
        default:
          ElMessage.error(error.response.data?.message || '请求失败')
      }
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  getCurrentUser: () => request.get('/auth/me')
}

export const userApi = {
  getUser: (id) => request.get(`/users/${id}`),
  updateUser: (data) => request.put('/users/me', data),
  getTransactions: (type) => request.get('/users/me/transactions', { params: { type } }),
  getTopByTimeBalance: () => request.get('/users/top/time-balance'),
  getTopByCreditScore: () => request.get('/users/top/credit-score')
}

export const serviceApi = {
  getRecent: () => request.get('/services'),
  getById: (id) => request.get(`/services/${id}`),
  search: (keyword) => request.get('/services/search', { params: { keyword } }),
  getByCategory: (category) => request.get(`/services/category/${category}`),
  getHot: () => request.get('/services/hot'),
  getMy: () => request.get('/services/my'),
  getByUser: (userId) => request.get(`/services/user/${userId}`),
  create: (data) => request.post('/services', data),
  update: (id, data) => request.put(`/services/${id}`, data),
  delete: (id) => request.delete(`/services/${id}`)
}

export const orderApi = {
  create: (data) => request.post('/orders', data),
  getById: (id) => request.get(`/orders/${id}`),
  accept: (id) => request.put(`/orders/${id}/accept`),
  complete: (id) => request.put(`/orders/${id}/complete`),
  cancel: (id) => request.put(`/orders/${id}/cancel`),
  rateProvider: (id, data) => request.post(`/orders/${id}/rate-provider`, data),
  rateConsumer: (id, data) => request.post(`/orders/${id}/rate-consumer`, data),
  getMyConsumerOrders: (status) => request.get('/orders/my/consumer', { params: { status } }),
  getMyProviderOrders: (status) => request.get('/orders/my/provider', { params: { status } })
}

export default request
