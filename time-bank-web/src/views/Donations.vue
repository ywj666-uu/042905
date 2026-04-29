<template>
  <div class="donations-page">
    <div class="page-header">
      <div class="header-content">
        <h1>爱心接力</h1>
        <p>将闲置物品或过剩的时间币捐赠给社区内的特定弱势群体</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="goDonateTime" v-if="userStore.isLoggedIn">
          <el-icon><Coin /></el-icon>
          捐赠时间币
        </el-button>
        <el-button type="success" @click="goDonateItem" v-if="userStore.isLoggedIn">
          <el-icon><Box /></el-icon>
          捐赠物品
        </el-button>
      </div>
    </div>
    
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="stat-card">
            <div class="stat-icon time">
              <el-icon :size="36"><Coin /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.totalTimeDonated || 0 }}</span>
              <span class="stat-label">已捐赠时间币</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="stat-card">
            <div class="stat-icon count">
              <el-icon :size="36"><List /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.totalDonationsCount || 0 }}</span>
              <span class="stat-label">累计捐赠次数</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="stat-card">
            <div class="stat-icon people">
              <el-icon :size="36"><UserFilled /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.activeBeneficiariesCount || 0 }}</span>
              <span class="stat-label">需要帮助的群体</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <div class="featured-section">
      <h3>爱心接力 - 特别推荐</h3>
      <el-carousel :interval="5000" arrow="always" class="featured-carousel">
        <el-carousel-item v-for="beneficiary in featuredBeneficiaries" :key="beneficiary.id">
          <div class="carousel-item">
            <div class="carousel-content">
              <div class="carousel-image">
                <img :src="beneficiary.imageUrl || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=community%20charity%20helping%20people&image_size=landscape_16_9'" alt="Featured" />
              </div>
              <div class="carousel-info">
                <el-tag type="danger" size="large" effect="dark">紧急求助</el-tag>
                <h2>{{ beneficiary.name }}</h2>
                <p class="type">{{ getBeneficiaryTypeLabel(beneficiary.type) }}</p>
                <p class="description">{{ beneficiary.description }}</p>
                <div class="progress-section">
                  <div class="progress-info">
                    <span>已收到捐赠: {{ beneficiary.totalReceived || 0 }} 时间币</span>
                  </div>
                  <el-progress 
                    :percentage="Math.min(100, (beneficiary.totalReceived || 0) * 10)" 
                    :stroke-width="12"
                    color="#f56c6c"
                  />
                </div>
                <div class="carousel-actions">
                  <el-button type="primary" size="large" @click="goDonateTo(beneficiary)">
                    <el-icon><Heart /></el-icon>
                    立即捐赠
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>
    
    <div class="beneficiaries-section">
      <div class="section-header">
        <h3>需要帮助的群体</h3>
        <el-select v-model="selectedType" placeholder="选择类型" @change="filterByType" clearable>
          <el-option 
            v-for="type in beneficiaryTypes" 
            :key="type" 
            :label="getBeneficiaryTypeLabel(type)" 
            :value="type" 
          />
        </el-select>
      </div>
      
      <div class="beneficiary-grid">
        <el-card
          v-for="beneficiary in beneficiaries"
          :key="beneficiary.id"
          class="beneficiary-card"
          shadow="hover"
        >
          <div class="card-image">
            <img :src="beneficiary.imageUrl || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=charity%20volunteer%20helping&image_size=square'" alt="Beneficiary" />
            <el-tag 
              v-if="beneficiary.featured" 
              class="featured-tag"
              type="danger"
              effect="dark"
            >
              <el-icon><Star /></el-icon>
              推荐
            </el-tag>
          </div>
          <div class="card-content">
            <div class="card-header">
              <h4>{{ beneficiary.name }}</h4>
              <el-tag size="small" :type="getBeneficiaryTypeTag(beneficiary.type)">
                {{ getBeneficiaryTypeLabel(beneficiary.type) }}
              </el-tag>
            </div>
            <p class="description">{{ beneficiary.description }}</p>
            <div class="needs-section" v-if="beneficiary.needsDescription">
              <el-icon><Warning /></el-icon>
              <span>需求: {{ beneficiary.needsDescription }}</span>
            </div>
            <div class="progress-section">
              <div class="progress-info">
                <span>已收到: {{ beneficiary.totalReceived || 0 }} 时间币</span>
                <span>捐赠次数: {{ beneficiary.donationCount || 0 }}</span>
              </div>
            </div>
            <div class="card-actions">
              <el-button size="small" @click="viewBeneficiary(beneficiary)">查看详情</el-button>
              <el-button 
                v-if="userStore.isLoggedIn" 
                size="small" 
                type="primary"
                @click="goDonateTo(beneficiary)"
              >
                <el-icon><Heart /></el-icon>
                捐赠
              </el-button>
            </div>
          </div>
        </el-card>
        
        <el-empty v-if="beneficiaries.length === 0 && !loading" description="暂无需要帮助的群体" />
      </div>
    </div>
    
    <div class="recent-donations-section">
      <h3>爱心榜 - 近期捐赠</h3>
      <div class="donation-list">
        <div
          v-for="donation in recentDonations"
          :key="donation.id"
          class="donation-item"
        >
          <div class="donor-info">
            <el-avatar :size="36">
              {{ donation.anonymous ? '匿' : (donation.donor?.nickname?.charAt(0) || '用') }}
            </el-avatar>
            <div class="donor-detail">
              <span class="name">
                {{ donation.anonymous ? '匿名爱心人士' : (donation.donor?.nickname || donation.donor?.username) }}
              </span>
              <span class="time">{{ formatTime(donation.createdAt) }}</span>
            </div>
          </div>
          <div class="donation-detail">
            <el-tag size="small" :type="donation.donationType === 'time' ? 'primary' : 'success'">
              {{ donation.donationType === 'time' ? '时间币' : '物品' }}
            </el-tag>
            <span class="amount" v-if="donation.donationType === 'time'">
              捐赠了 {{ donation.timeAmount }} 时间币
            </span>
            <span class="amount" v-else>
              捐赠了 {{ donation.itemName }}
            </span>
          </div>
          <div class="message" v-if="donation.donorMessage">
            "{{ donation.donorMessage }}"
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog v-model="showBeneficiaryDialog" title="受助对象详情" width="600px">
      <div v-if="selectedBeneficiary">
        <el-image 
          :src="selectedBeneficiary.imageUrl || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=community%20charity%20help&image_size=landscape_16_9'" 
          fit="cover"
          style="width: 100%; height: 200px; border-radius: 8px; margin-bottom: 20px;"
        />
        <div class="detail-header">
          <h3>{{ selectedBeneficiary.name }}</h3>
          <el-tag :type="getBeneficiaryTypeTag(selectedBeneficiary.type)">
            {{ getBeneficiaryTypeLabel(selectedBeneficiary.type) }}
          </el-tag>
        </div>
        <p class="detail-description">{{ selectedBeneficiary.description }}</p>
        <div class="detail-section" v-if="selectedBeneficiary.needsDescription">
          <h4>需求说明</h4>
          <p>{{ selectedBeneficiary.needsDescription }}</p>
        </div>
        <div class="detail-stats">
          <div class="stat-item">
            <span class="value">{{ selectedBeneficiary.totalReceived || 0 }}</span>
            <span class="label">已收到捐赠(时间币)</span>
          </div>
          <div class="stat-item">
            <span class="value">{{ selectedBeneficiary.donationCount || 0 }}</span>
            <span class="label">捐赠次数</span>
          </div>
        </div>
        <div class="contact-info" v-if="selectedBeneficiary.contactPerson">
          <h4>联系方式</h4>
          <p>联系人: {{ selectedBeneficiary.contactPerson }}</p>
          <p>电话: {{ selectedBeneficiary.contactPhone }}</p>
          <p>地址: {{ selectedBeneficiary.address }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="showBeneficiaryDialog = false">关闭</el-button>
        <el-button 
          type="primary" 
          v-if="userStore.isLoggedIn"
          @click="goDonateTo(selectedBeneficiary)"
        >
          立即捐赠
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { donationApi } from '@/api'
import { ElMessage } from 'element-plus'
import { 
  Coin, Box, List, UserFilled, Heart, Star, 
  Warning, Timer, HomeFilled
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const stats = ref({
  totalTimeDonated: 0,
  totalDonationsCount: 0,
  activeBeneficiariesCount: 0
})
const featuredBeneficiaries = ref([])
const beneficiaries = ref([])
const recentDonations = ref([])
const beneficiaryTypes = ref([])
const selectedType = ref('')
const showBeneficiaryDialog = ref(false)
const selectedBeneficiary = ref(null)

const beneficiaryTypeMap = {
  elderly: { label: '孤寡老人', tag: 'primary' },
  children: { label: '困境儿童', tag: 'warning' },
  disabled: { label: '残障人士', tag: 'danger' },
  single_parent: { label: '单亲家庭', tag: 'info' },
  low_income: { label: '低收入家庭', tag: 'success' },
  other: { label: '其他', tag: '' }
}

function getBeneficiaryTypeLabel(type) {
  return beneficiaryTypeMap[type]?.label || type
}

function getBeneficiaryTypeTag(type) {
  return beneficiaryTypeMap[type]?.tag || 'info'
}

function formatTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = (now - date) / 1000
  
  if (diff < 60) return '刚刚'
  if (diff < 3600) return `${Math.floor(diff / 60)} 分钟前`
  if (diff < 86400) return `${Math.floor(diff / 3600)} 小时前`
  if (diff < 604800) return `${Math.floor(diff / 86400)} 天前`
  
  return date.toLocaleDateString('zh-CN')
}

function goDonateTime() {
  router.push('/donate-time')
}

function goDonateItem() {
  router.push('/donate-item')
}

function goDonateTo(beneficiary) {
  selectedBeneficiary.value = beneficiary
  showBeneficiaryDialog.value = false
  router.push({ 
    path: '/donate-time', 
    query: { 
      beneficiaryId: beneficiary.id,
      beneficiaryName: beneficiary.name
    }
  })
}

function viewBeneficiary(beneficiary) {
  selectedBeneficiary.value = beneficiary
  showBeneficiaryDialog.value = true
}

async function filterByType() {
  try {
    let res
    if (selectedType.value) {
      res = await donationApi.getBeneficiariesByType(selectedType.value)
    } else {
      res = await donationApi.getBeneficiaries()
    }
    if (res.data.success) {
      beneficiaries.value = res.data.data || []
    }
  } catch (error) {
    console.error('筛选受助对象失败:', error)
  }
}

async function fetchStats() {
  try {
    const res = await donationApi.getStats()
    if (res.data.success) {
      stats.value = res.data.data || {}
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

async function fetchFeaturedBeneficiaries() {
  try {
    const res = await donationApi.getFeaturedBeneficiaries()
    if (res.data.success) {
      featuredBeneficiaries.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取推荐受助对象失败:', error)
  }
}

async function fetchBeneficiaries() {
  loading.value = true
  try {
    const res = await donationApi.getBeneficiaries()
    if (res.data.success) {
      beneficiaries.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取受助对象失败:', error)
  } finally {
    loading.value = false
  }
}

async function fetchRecentDonations() {
  try {
    const res = await donationApi.getRecent(10)
    if (res.data.success) {
      recentDonations.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取近期捐赠失败:', error)
  }
}

async function fetchBeneficiaryTypes() {
  try {
    const res = await donationApi.getBeneficiaryTypes()
    if (res.data.success) {
      beneficiaryTypes.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取受助类型失败:', error)
  }
}

onMounted(() => {
  fetchStats()
  fetchFeaturedBeneficiaries()
  fetchBeneficiaries()
  fetchRecentDonations()
  fetchBeneficiaryTypes()
})
</script>

<style scoped>
.donations-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%);
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h1 {
  color: #fff;
  font-size: 28px;
  margin: 0 0 10px 0;
}

.header-content p {
  color: rgba(255, 255, 255, 0.8);
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 15px;
}

.stats-section {
  margin-bottom: 30px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 70px;
  height: 70px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon.time {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.stat-icon.count {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.stat-icon.people {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.featured-section {
  margin-bottom: 30px;
}

.featured-section h3 {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 20px 0;
  color: #303133;
}

.featured-carousel {
  height: 350px;
  border-radius: 12px;
  overflow: hidden;
}

.carousel-item {
  height: 100%;
  background: linear-gradient(135deg, #fff5f5 0%, #fff7e6 100%);
}

.carousel-content {
  display: flex;
  height: 100%;
  padding: 40px;
}

.carousel-image {
  flex-shrink: 0;
  width: 400px;
  height: 270px;
  border-radius: 12px;
  overflow: hidden;
  margin-right: 40px;
}

.carousel-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.carousel-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.carousel-info h2 {
  font-size: 32px;
  margin: 15px 0 10px 0;
  color: #303133;
}

.carousel-info .type {
  font-size: 16px;
  color: #f56c6c;
  margin: 0 0 15px 0;
}

.carousel-info .description {
  font-size: 15px;
  color: #606266;
  line-height: 1.6;
  margin: 0 0 20px 0;
}

.progress-section {
  margin-bottom: 20px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 14px;
  color: #606266;
}

.carousel-actions {
  display: flex;
  gap: 15px;
}

.beneficiaries-section {
  margin-bottom: 30px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h3 {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  color: #303133;
}

.beneficiary-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.beneficiary-card {
  transition: all 0.3s;
}

.beneficiary-card:hover {
  transform: translateY(-4px);
}

.card-image {
  position: relative;
  height: 180px;
  border-radius: 8px;
  overflow: hidden;
  margin: -15px -15px 15px -15px;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.featured-tag {
  position: absolute;
  top: 10px;
  right: 10px;
}

.card-content .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.card-content h4 {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  color: #303133;
}

.card-content .description {
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
  margin: 0 0 15px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.needs-section {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px;
  background: #fff7e6;
  border-radius: 8px;
  margin-bottom: 15px;
  font-size: 13px;
  color: #e6a23c;
}

.needs-section .el-icon {
  flex-shrink: 0;
  margin-top: 2px;
}

.progress-section .progress-info {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #909399;
}

.card-actions {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

.recent-donations-section {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.recent-donations-section h3 {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 20px 0;
  color: #303133;
}

.donation-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.donation-item {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.donor-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}

.donor-detail {
  display: flex;
  flex-direction: column;
}

.donor-detail .name {
  font-weight: 500;
  color: #303133;
}

.donor-detail .time {
  font-size: 12px;
  color: #909399;
}

.donation-detail {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.donation-detail .amount {
  font-size: 14px;
  color: #606266;
}

.donation-item .message {
  font-style: italic;
  color: #909399;
  font-size: 13px;
  padding-left: 8px;
  border-left: 3px solid #e6a23c;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.detail-header h3 {
  font-size: 22px;
  margin: 0;
}

.detail-description {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 20px;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section h4 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 10px 0;
  color: #303133;
}

.detail-section p {
  color: #606266;
  margin: 5px 0;
}

.detail-stats {
  display: flex;
  gap: 40px;
  margin-bottom: 20px;
}

.detail-stats .stat-item {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.detail-stats .stat-item .value {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
}

.detail-stats .stat-item .label {
  font-size: 13px;
  color: #909399;
}

.contact-info {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.contact-info h4 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 10px 0;
  color: #303133;
}

.contact-info p {
  margin: 5px 0;
  color: #606266;
}
</style>
