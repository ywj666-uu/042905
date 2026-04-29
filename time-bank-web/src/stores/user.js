import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi, userApi } from '@/api'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  
  const isLoggedIn = computed(() => !!token.value && !!userInfo.value)
  
  async function login(username, password) {
    try {
      const response = await authApi.login({ username, password })
      const { token: jwtToken, user } = response.data.data
      
      token.value = jwtToken
      userInfo.value = user
      
      localStorage.setItem('token', jwtToken)
      localStorage.setItem('userInfo', JSON.stringify(user))
      
      ElMessage.success('登录成功')
      return true
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '登录失败')
      return false
    }
  }
  
  async function register(userData) {
    try {
      await authApi.register(userData)
      ElMessage.success('注册成功，请登录')
      return true
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '注册失败')
      return false
    }
  }
  
  async function fetchUserInfo() {
    try {
      const response = await authApi.getCurrentUser()
      const user = response.data.data
      userInfo.value = user
      localStorage.setItem('userInfo', JSON.stringify(user))
    } catch (error) {
      logout()
    }
  }
  
  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    ElMessage.success('已退出登录')
  }
  
  async function updateProfile(data) {
    try {
      const response = await userApi.updateUser(data)
      if (response.data.success) {
        userInfo.value = response.data.data
        localStorage.setItem('userInfo', JSON.stringify(response.data.data))
        ElMessage.success('更新成功')
        return true
      }
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '更新失败')
    }
    return false
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    login,
    register,
    fetchUserInfo,
    logout,
    updateProfile
  }
})
