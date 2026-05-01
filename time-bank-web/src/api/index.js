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

export const futureTaskApi = {
  getOpen: () => request.get('/future-tasks'),
  getById: (id) => request.get(`/future-tasks/${id}`),
  create: (data) => request.post('/future-tasks', data),
  accept: (id) => request.post(`/future-tasks/${id}/accept`),
  complete: (id) => request.post(`/future-tasks/${id}/complete`),
  cancel: (id) => request.post(`/future-tasks/${id}/cancel`),
  increaseReward: (id, extraAmount) => request.post(`/future-tasks/${id}/increase-reward`, null, { params: { extraAmount } }),
  getMyPublished: () => request.get('/future-tasks/my/published'),
  getMyAccepted: () => request.get('/future-tasks/my/accepted'),
  search: (keyword) => request.get('/future-tasks/search', { params: { keyword } }),
  getByCategory: (category) => request.get(`/future-tasks/category/${category}`),
  getUpcoming: (days) => request.get('/future-tasks/upcoming', { params: { days } })
}

export const skillFusionApi = {
  getRecruiting: () => request.get('/fusion-tasks'),
  getActive: () => request.get('/fusion-tasks/active'),
  getById: (id) => request.get(`/fusion-tasks/${id}`),
  create: (data) => request.post('/fusion-tasks', data),
  join: (id, data) => request.post(`/fusion-tasks/${id}/join`, data),
  leave: (id) => request.post(`/fusion-tasks/${id}/leave`),
  start: (id) => request.post(`/fusion-tasks/${id}/start`),
  complete: (id) => request.post(`/fusion-tasks/${id}/complete`),
  updateMemberWeight: (taskId, memberId, newWeight) => request.post(`/fusion-tasks/${taskId}/members/${memberId}/weight`, null, { params: { newWeight } }),
  getMembers: (id) => request.get(`/fusion-tasks/${id}/members`),
  getMyPublished: () => request.get('/fusion-tasks/my/published'),
  getMyJoined: () => request.get('/fusion-tasks/my/joined'),
  search: (keyword) => request.get('/fusion-tasks/search', { params: { keyword } }),
  getRequirements: (taskId) => request.get(`/fusion-tasks/${taskId}/requirements`),
  addRequirement: (taskId, data) => request.post(`/fusion-tasks/${taskId}/requirements`, data),
  removeRequirement: (taskId, requirementId) => request.delete(`/fusion-tasks/${taskId}/requirements/${requirementId}`)
}

export const dynamicRateApi = {
  getAll: () => request.get('/rates'),
  getById: (id) => request.get(`/rates/${id}`),
  getCurrent: (category) => request.get(`/rates/current/${category}`),
  create: (data) => request.post('/rates', data),
  update: (id, data) => request.put(`/rates/${id}`, data),
  delete: (id) => request.delete(`/rates/${id}`),
  getByCategory: (category) => request.get(`/rates/category/${category}`),
  adjustByDemand: (category, supplyCount, demandCount) => request.post('/rates/adjust/demand', null, { params: { category, supplyCount, demandCount } }),
  adjustByWeather: (category, weatherCondition) => request.post('/rates/adjust/weather', null, { params: { category, weatherCondition } }),
  getLogs: (limit) => request.get('/rates/logs', { params: { limit } }),
  getLogsByCategory: (category, hours) => request.get(`/rates/logs/${category}`, { params: { hours } }),
  getInfo: () => request.get('/rates/info')
}

export const ocrRecordApi = {
  getMy: () => request.get('/ocr-records'),
  getById: (id) => request.get(`/ocr-records/${id}`),
  create: (data) => request.post('/ocr-records', data),
  retry: (id) => request.post(`/ocr-records/${id}/retry`),
  verify: (id, data) => request.post(`/ocr-records/${id}/verify`, data),
  delete: (id) => request.delete(`/ocr-records/${id}`),
  getPending: () => request.get('/ocr-records/pending'),
  getPendingVerification: () => request.get('/ocr-records/pending-verification'),
  getByOrder: (orderId) => request.get(`/ocr-records/order/${orderId}`),
  getMyStats: () => request.get('/ocr-records/stats/my'),
  getRecent: (limit) => request.get('/ocr-records/recent', { params: { limit } }),
  getInfo: () => request.get('/ocr-records/info')
}

export const donationApi = {
  getPublic: () => request.get('/donations/public'),
  getRecent: (limit) => request.get('/donations/recent', { params: { limit } }),
  getMy: () => request.get('/donations/my'),
  getById: (id) => request.get(`/donations/${id}`),
  createTimeDonation: (data) => request.post('/donations/time', data),
  createItemDonation: (data) => request.post('/donations/item', data),
  approve: (id) => request.post(`/donations/${id}/approve`),
  reject: (id, data) => request.post(`/donations/${id}/reject`, data),
  completeItem: (id) => request.post(`/donations/${id}/complete`),
  updateFeedback: (id, data) => request.post(`/donations/${id}/feedback`, data),
  getPendingApproval: () => request.get('/donations/pending-approval'),
  getBeneficiaries: () => request.get('/donations/beneficiaries'),
  getFeaturedBeneficiaries: () => request.get('/donations/beneficiaries/featured'),
  getBeneficiaryById: (id) => request.get(`/donations/beneficiaries/${id}`),
  getBeneficiariesByType: (type) => request.get(`/donations/beneficiaries/type/${type}`),
  createBeneficiary: (data) => request.post('/donations/beneficiaries', data),
  updateBeneficiary: (id, data) => request.put(`/donations/beneficiaries/${id}`, data),
  deactivateBeneficiary: (id) => request.delete(`/donations/beneficiaries/${id}`),
  getStats: () => request.get('/donations/stats'),
  getBeneficiaryTypes: () => request.get('/donations/beneficiary-types'),
  search: (keyword) => request.get('/donations/search', { params: { keyword } })
}

export const userProfileApi = {
  getMyProfile: () => request.get('/user-profile/me'),
  getUserProfile: (userId) => request.get(`/user-profile/user/${userId}`),
  updateMyProfile: (data) => request.post('/user-profile/me', data),
  updateVector: () => request.post('/user-profile/me/update-vector'),
  getTopDonators: (limit) => request.get('/user-profile/top/donators', { params: { limit } }),
  getTopServiceProviders: (limit) => request.get('/user-profile/top/service-providers', { params: { limit } }),
  getMyStats: () => request.get('/user-profile/me/stats'),
  getPersonaStats: () => request.get('/user-profile/persona/stats')
}

export const recommendationApi = {
  getMyRecommendations: (type, limit) => request.get('/recommendations/me', { params: { type, limit } }),
  getServiceRecommendations: (limit) => request.get('/recommendations/me/services', { params: { limit } }),
  getBeneficiaryRecommendations: (limit) => request.get('/recommendations/me/beneficiaries', { params: { limit } }),
  getSkillFusionRecommendations: (limit) => request.get('/recommendations/me/skill-fusion', { params: { limit } }),
  getFutureTaskRecommendations: (limit) => request.get('/recommendations/me/future-tasks', { params: { limit } }),
  generateRecommendations: (limit) => request.post('/recommendations/me/generate', null, { params: { limit } }),
  markAsDisplayed: (id) => request.post(`/recommendations/${id}/displayed`),
  markAsClicked: (id) => request.post(`/recommendations/${id}/clicked`),
  markAsInteracted: (id) => request.post(`/recommendations/${id}/interacted`),
  getMyStats: () => request.get('/recommendations/me/stats'),
  getTypes: () => request.get('/recommendations/types')
}

export const arTreasureApi = {
  getActiveHunts: (city, latitude, longitude, radiusKm) => request.get('/ar-treasure/public/active', { params: { city, latitude, longitude, radiusKm } }),
  getHuntById: (huntId) => request.get(`/ar-treasure/public/${huntId}`),
  getHuntTreasures: (huntId) => request.get(`/ar-treasure/public/${huntId}/treasures`),
  getNearbyTreasures: (huntId, latitude, longitude, radiusMeters) => request.get(`/ar-treasure/public/${huntId}/treasures/nearby`, { params: { latitude, longitude, radiusMeters } }),
  createDonationHunt: (data) => request.post('/ar-treasure/create', data),
  activateHunt: (huntId) => request.post(`/ar-treasure/${huntId}/activate`),
  pauseHunt: (huntId) => request.post(`/ar-treasure/${huntId}/pause`),
  completeHunt: (huntId) => request.post(`/ar-treasure/${huntId}/complete`),
  discoverTreasure: (treasureId, data) => request.post(`/ar-treasure/treasure/${treasureId}/discover`, data),
  revealNextTreasure: (huntId, currentOrder) => request.post(`/ar-treasure/${huntId}/treasure/next`, null, { params: { currentOrder } }),
  getMyCreatedHunts: () => request.get('/ar-treasure/me/created'),
  getMyFoundTreasures: () => request.get('/ar-treasure/me/found-treasures'),
  getSystemInfo: () => request.get('/ar-treasure/public/status/info')
}

export const crossCityApi = {
  initiateTransfer: (data) => request.post('/cross-city/transfer', data),
  getTransferByTransferId: (transferId) => request.get(`/cross-city/transfer/${transferId}`),
  getTransferById: (id) => request.get(`/cross-city/transfer/id/${id}`),
  getMyTransfers: (status) => request.get('/cross-city/me/transfers', { params: { status } }),
  getCityTransfers: (city) => request.get(`/cross-city/public/city/${city}/transfers`),
  getCityStats: (city) => request.get(`/cross-city/public/city/${city}/stats`),
  getExchangeRates: () => request.get('/cross-city/public/exchange-rates'),
  getExchangeRate: (fromCity, toCity) => request.get(`/cross-city/public/exchange-rate/${fromCity}/${toCity}`),
  cancelTransfer: (transferId) => request.post(`/cross-city/transfer/${transferId}/cancel`),
  getSupportedCities: () => request.get('/cross-city/public/cities'),
  getTransferTypes: () => request.get('/cross-city/public/transfer-types')
}

export const blockchainApi = {
  getInfo: () => request.get('/blockchain/public/info'),
  getLatestBlock: () => request.get('/blockchain/public/blocks/latest'),
  getBlockHeight: () => request.get('/blockchain/public/blocks/height'),
  getBlockByNumber: (blockNumber) => request.get(`/blockchain/public/blocks/${blockNumber}`),
  getBlockByHash: (blockHash) => request.get(`/blockchain/public/blocks/hash/${blockHash}`),
  getBlocksByCity: (city) => request.get(`/blockchain/public/blocks/city/${city}`),
  getRecentBlocks: (count) => request.get(`/blockchain/public/blocks/recent/${count}`),
  createGenesisBlock: () => request.post('/blockchain/genesis'),
  manualMine: () => request.post('/blockchain/mine'),
  submitManualBlock: (data) => request.post('/blockchain/submit', data),
  getDetailedStats: () => request.get('/blockchain/public/stats'),
  getProtocolInfo: () => request.get('/blockchain/public/protocol/info')
}

export const digitalCNYApi = {
  getSystemStatus: () => request.get('/digital-cny/public/status'),
  getTransactionByTransactionId: (transactionId) => request.get(`/digital-cny/public/transaction/${transactionId}`),
  getTransactionByTransferId: (transferId) => request.get(`/digital-cny/public/transfer/${transferId}`),
  getMyWallet: () => request.get('/digital-cny/me/wallet'),
  getMyTransactions: (status) => request.get('/digital-cny/me/transactions', { params: { status } }),
  createWallet: () => request.post('/digital-cny/me/wallet/create'),
  simulateTransfer: (data) => request.post('/digital-cny/simulate/transfer', data),
  getCityStats: (city) => request.get(`/digital-cny/public/city/${city}/stats`),
  getTransactionTypes: () => request.get('/digital-cny/public/transaction-types'),
  getStatuses: () => request.get('/digital-cny/public/statuses'),
  getSmartContractInfo: () => request.get('/digital-cny/public/smart-contract/info')
}

export default request
