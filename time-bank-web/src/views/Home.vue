<template>
  <div class="home-page">
    <el-header v-if="!userStore.isLoggedIn">
      <div class="header-content">
        <div class="header-left">
          <h1 class="title">社区互助时间银行</h1>
          <p class="subtitle">存储时间，兑换帮助</p>
          <p class="desc">通过志愿服务赚取"时间币"，用"时间币"兑换他人帮助</p>
          <div class="header-actions">
            <router-link to="/register" class="btn-primary">立即加入</router-link>
            <router-link to="/services" class="btn-outline">浏览服务</router-link>
          </div>
        </div>
        <div class="header-right">
          <div class="stats-card">
            <div class="stat-item">
              <span class="stat-value">1000+</span>
              <span class="stat-label">注册用户</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">5000+</span>
              <span class="stat-label">服务完成</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">10000+</span>
              <span class="stat-label">时间币流通</span>
            </div>
          </div>
        </div>
      </div>
    </el-header>
    
    <div v-if="userStore.isLoggedIn" class="user-welcome">
      <div class="welcome-content">
        <div class="welcome-text">
          <h2>欢迎回来，{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}！</h2>
          <p>继续用您的时间帮助更多的人</p>
        </div>
        <div class="user-stats">
          <div class="stat-card">
            <el-icon :size="30" color="#409eff"><Clock /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ userStore.userInfo?.timeBalance || 0 }}</span>
              <span class="stat-label">时间余额</span>
            </div>
          </div>
          <div class="stat-card">
            <el-icon :size="30" color="#e6a23c"><Star /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ userStore.userInfo?.creditScore || 100 }}</span>
              <span class="stat-label">信用分</span>
            </div>
          </div>
          <div class="stat-card">
            <el-icon :size="30" color="#67c23a"><Service /></el-icon>
            <div class="stat-info">
              <span class="stat-value">{{ userStore.userInfo?.totalServices || 0 }}</span>
              <span class="stat-label">服务次数</span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="main-content">
      <category-list @category-change="handleCategoryChange" />
      
      <div class="services-section">
        <div class="section-header">
          <h3>热门服务</h3>
          <router-link to="/services" class="more-link">查看全部 ></router-link>
        </div>
        <el-row :gutter="20">
          <el-col :span="8" v-for="service in hotServices" :key="service.id">
            <service-card :service="service" />
          </el-col>
        </el-row>
      </div>
      
      <div class="services-section mt-40">
        <div class="section-header">
          <h3>最新发布</h3>
        </div>
        <el-row :gutter="20">
          <el-col :span="8" v-for="service in recentServices" :key="service.id">
            <service-card :service="service" />
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { serviceApi } from '@/api'
import CategoryList from '@/components/CategoryList.vue'
import ServiceCard from '@/components/ServiceCard.vue'

const userStore = useUserStore()

const hotServices = ref([])
const recentServices = ref([])

onMounted(async () => {
  await fetchServices()
})

async function fetchServices() {
  try {
    const hotRes = await serviceApi.getHot()
    if (hotRes.data.success) {
      hotServices.value = hotRes.data.data.slice(0, 6)
    }
    
    const recentRes = await serviceApi.getRecent()
    if (recentRes.data.success) {
      recentServices.value = recentRes.data.data.slice(0, 6)
    }
  } catch (error) {
    console.error('获取服务列表失败:', error)
  }
}

function handleCategoryChange(category) {
  if (category) {
    window.location.href = `/services?category=${encodeURIComponent(category)}`
  }
}
</script>

<style scoped>
.home-page {
  min-height: calc(100vh - 60px);
}

el-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  height: auto !important;
  padding: 60px 0;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-left {
  flex: 1;
  color: #fff;
}

.title {
  font-size: 42px;
  font-weight: bold;
  margin-bottom: 10px;
}

.subtitle {
  font-size: 24px;
  margin-bottom: 15px;
  opacity: 0.9;
}

.desc {
  font-size: 16px;
  opacity: 0.8;
  margin-bottom: 30px;
}

.header-actions {
  display: flex;
  gap: 15px;
}

.btn-primary, .btn-outline {
  padding: 12px 30px;
  border-radius: 25px;
  font-size: 16px;
  text-decoration: none;
  transition: all 0.3s;
}

.btn-primary {
  background: #fff;
  color: #667eea;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn-outline {
  border: 2px solid #fff;
  color: #fff;
}

.btn-outline:hover {
  background: rgba(255, 255, 255, 0.1);
}

.header-right {
  flex-shrink: 0;
}

.stats-card {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 25px 35px;
  display: flex;
  gap: 40px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #fff;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
}

.stat-label {
  font-size: 14px;
  opacity: 0.8;
  margin-top: 5px;
}

.user-welcome {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 0;
}

.welcome-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-text {
  color: #fff;
}

.welcome-text h2 {
  font-size: 28px;
  margin-bottom: 10px;
}

.welcome-text p {
  font-size: 16px;
  opacity: 0.8;
}

.user-stats {
  display: flex;
  gap: 30px;
}

.user-stats .stat-card {
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 20px 30px;
  display: flex;
  align-items: center;
  gap: 15px;
  color: #fff;
}

.user-stats .stat-value {
  font-size: 24px;
  font-weight: bold;
  display: block;
}

.user-stats .stat-label {
  font-size: 13px;
  opacity: 0.8;
}

.main-content {
  max-width: 1200px;
  margin: 30px auto;
  padding: 0 20px;
}

.services-section {
  margin-top: 30px;
}

.mt-40 {
  margin-top: 40px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.more-link {
  color: #409eff;
  text-decoration: none;
  font-size: 14px;
}

.more-link:hover {
  text-decoration: underline;
}
</style>
