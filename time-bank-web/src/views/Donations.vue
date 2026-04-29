<template>
  <div class="donations-page" ref="pageRef">
    <DonationSuccess
      v-model:visible="showSuccessModal"
      :donation-info="successDonationInfo"
      :ranking-info="rankingInfo"
      @close="handleSuccessClose"
    />
    
    <div class="page-header">
      <div class="header-content">
        <h1>爱心接力</h1>
        <p>将闲置物品或过剩的时间币捐赠给社区内的特定弱势群体</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="goDonateTime" v-if="userStore.isLoggedIn">
          <el-icon><Coin /></el-icon>
          <span class="btn-text">捐赠时间币</span>
        </el-button>
        <el-button type="success" @click="goDonateItem" v-if="userStore.isLoggedIn">
          <el-icon><Box /></el-icon>
          <span class="btn-text">捐赠物品</span>
        </el-button>
      </div>
    </div>
    
    <div class="stats-section">
      <el-row :gutter="mobile ? 10 : 20">
        <el-col :xs="12" :sm="8">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-icon time">
              <el-icon :size="28"><Coin /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value" :class="{ 'animate-up': statsChanged }">
                {{ stats.totalTimeDonated || 0 }}
              </span>
              <span class="stat-label">已捐赠时间币</span>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="8">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-icon count">
              <el-icon :size="28"><List /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value" :class="{ 'animate-up': statsChanged }">
                {{ stats.totalDonationsCount || 0 }}
              </span>
              <span class="stat-label">累计捐赠次数</span>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="8">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-icon people">
              <el-icon :size="28"><UserFilled /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value" :class="{ 'animate-up': statsChanged }">
                {{ stats.activeBeneficiariesCount || 0 }}
              </span>
              <span class="stat-label">需要帮助的群体</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <div class="featured-section" v-if="featuredBeneficiaries.length > 0">
      <div class="section-header">
        <h3>爱心接力 - 特别推荐</h3>
      </div>
      <el-carousel 
        :interval="5000" 
        arrow="hover" 
        class="featured-carousel"
        :height="mobile ? 'auto' : '350px'"
        indicator-position="outside"
      >
        <el-carousel-item v-for="beneficiary in featuredBeneficiaries" :key="beneficiary.id">
          <div class="carousel-item">
            <div class="carousel-content" :class="{ 'mobile-layout': mobile }">
              <div class="carousel-image-wrapper">
                <div class="carousel-image">
                  <LazyImage
                    :src="beneficiary.imageUrl || getPlaceholderImage('charity')"
                    :alt="beneficiary.name"
                    :aria-label="`${beneficiary.name} 受助对象图片`"
                    class="responsive-image"
                  />
                </div>
              </div>
              <div class="carousel-info">
                <el-tag v-if="beneficiary.featured" type="danger" size="large" effect="dark" class="urgent-tag">
                  <el-icon><Star /></el-icon>
                  紧急求助
                </el-tag>
                <h2>{{ beneficiary.name }}</h2>
                <p class="type">{{ getBeneficiaryTypeLabel(beneficiary.type) }}</p>
                <p class="description">{{ beneficiary.description }}</p>
                
                <div class="progress-section">
                  <div class="progress-info">
                    <span class="progress-label">已收到捐赠</span>
                    <span class="progress-value">{{ beneficiary.totalReceived || 0 }} 时间币</span>
                  </div>
                  <el-progress 
                    :percentage="Math.min(100, (beneficiary.totalReceived || 0) * 10)" 
                    :stroke-width="mobile ? 8 : 12"
                    :color="getProgressColor(beneficiary.totalReceived)"
                    :show-text="false"
                  />
                  <div class="progress-meta">
                    <span>目标: {{ beneficiary.targetAmount || 100 }} 时间币</span>
                    <span>{{ getProgressPercent(beneficiary.totalReceived, beneficiary.targetAmount) }}%</span>
                  </div>
                </div>
                
                <div class="carousel-actions">
                  <el-button size="small" @click="viewBeneficiary(beneficiary)">
                    查看详情
                  </el-button>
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
    
    <div class="beneficiaries-section" id="beneficiaries">
      <div class="section-header">
        <h3>需要帮助的群体</h3>
        <div class="header-actions">
          <el-select 
            v-model="selectedType" 
            placeholder="选择类型" 
            @change="filterByType" 
            clearable
            size="small"
            style="width: 140px"
          >
            <el-option 
              v-for="type in beneficiaryTypes" 
              :key="type" 
              :label="getBeneficiaryTypeLabel(type)" 
              :value="type" 
            />
          </el-select>
        </div>
      </div>
      
      <div class="beneficiary-grid" :class="{ 'single-column': mobile }">
        <el-card
          v-for="beneficiary in beneficiaries"
          :key="beneficiary.id"
          class="beneficiary-card"
          shadow="hover"
          @click="viewBeneficiary(beneficiary)"
        >
          <div class="card-image">
            <LazyImage
              :src="beneficiary.imageUrl || getPlaceholderImage('volunteer')"
              :alt="beneficiary.name"
              :aria-label="`${beneficiary.name} 受助对象图片，已收到 ${beneficiary.totalReceived || 0} 时间币`"
              class="card-image-img"
            />
            <div class="card-overlay">
              <el-button type="primary" text @click.stop="goDonateTo(beneficiary)">
                <el-icon><Heart /></el-icon>
                捐赠
              </el-button>
            </div>
            <el-tag 
              v-if="beneficiary.featured" 
              class="featured-tag"
              type="danger"
              effect="dark"
              size="small"
            >
              <el-icon><Star /></el-icon>
              推荐
            </el-tag>
            <el-tag 
              v-if="beneficiary.totalReceived && beneficiary.totalReceived < 20"
              class="need-tag"
              type="warning"
              effect="dark"
              size="small"
            >
              急需帮助
            </el-tag>
          </div>
          <div class="card-content">
            <div class="card-header-row">
              <h4>{{ beneficiary.name }}</h4>
              <el-tag size="small" :type="getBeneficiaryTypeTag(beneficiary.type)">
                {{ getBeneficiaryTypeLabel(beneficiary.type) }}
              </el-tag>
            </div>
            <p class="description">{{ beneficiary.description }}</p>
            
            <div class="needs-section" v-if="beneficiary.needsDescription">
              <el-icon><Warning /></el-icon>
              <span>{{ beneficiary.needsDescription }}</span>
            </div>
            
            <div 
              class="card-progress"
              role="img"
              :aria-label="`捐赠进度：已收到 ${beneficiary.totalReceived || 0} 时间币，目标 ${beneficiary.targetAmount || 100} 时间币，完成 ${getProgressPercent(beneficiary.totalReceived, beneficiary.targetAmount)}%`"
            >
              <div class="progress-bar-wrapper">
                <div 
                  class="progress-bar" 
                  :style="{ width: getProgressPercent(beneficiary.totalReceived, beneficiary.targetAmount) + '%' }"
                  role="progressbar"
                  :aria-valuenow="getProgressPercent(beneficiary.totalReceived, beneficiary.targetAmount)"
                  aria-valuemin="0"
                  aria-valuemax="100"
                ></div>
              </div>
              <div class="progress-stats">
                <span class="received">{{ beneficiary.totalReceived || 0 }} 已收到</span>
                <span class="count">{{ beneficiary.donationCount || 0 }} 次捐赠</span>
              </div>
            </div>
            
            <div class="card-actions">
              <el-button size="small" text @click.stop="viewBeneficiary(beneficiary)">
                查看详情
              </el-button>
              <el-button 
                v-if="userStore.isLoggedIn" 
                size="small" 
                type="primary"
                @click.stop="goDonateTo(beneficiary)"
              >
                <el-icon><Heart /></el-icon>
                立即捐赠
              </el-button>
            </div>
          </div>
        </el-card>
        
        <el-empty v-if="beneficiaries.length === 0 && !loading" description="暂无需要帮助的群体" />
      </div>
    </div>
    
    <div class="chart-section" id="ranking">
      <div class="section-header">
        <h3>爱心捐赠分布</h3>
        <div class="header-actions">
          <el-button-group>
            <el-button 
              :type="chartView === 'pie' ? 'primary' : 'default'"
              size="small"
              @click="chartView = 'pie'"
            >
              环形图
            </el-button>
            <el-button 
              :type="chartView === 'ranking' ? 'primary' : 'default'"
              size="small"
              @click="chartView = 'ranking'"
            >
              排行榜
            </el-button>
          </el-button-group>
        </div>
      </div>
      
      <div class="chart-content-wrapper">
        <div v-if="chartView === 'pie'" class="chart-wrapper">
          <DonationChart
            :data="chartData"
            title="爱心捐赠分布"
            :loading="loading"
          />
        </div>
        
        <div v-else class="ranking-wrapper">
          <DonationRanking
            :data="rankingData"
            title="爱心排行榜"
            :loading="loading"
            :show-refresh="true"
            :highlighted-id="userStore.userInfo?.id"
            @refresh="handleRankingRefresh"
          />
        </div>
      </div>
    </div>
    
    <div class="recent-section" v-if="recentDonations.length > 0">
      <div class="section-header">
        <h3>近期爱心捐赠</h3>
        <el-button type="primary" text size="small" @click="scrollToRanking">
          查看完整排行榜
          <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      
      <div class="donation-stream">
        <div
          v-for="(donation, index) in recentDonations"
          :key="donation.id"
          class="stream-item"
          :class="{ 'animate-in': streamAnimating }"
          :style="{ animationDelay: `${index * 0.1}s` }"
        >
          <div class="stream-avatar">
            <el-avatar :size="40">
              {{ donation.anonymous ? '匿' : (donation.donor?.nickname?.charAt(0) || '用') }}
            </el-avatar>
          </div>
          <div class="stream-content">
            <div class="stream-header">
              <span class="donor-name">
                {{ donation.anonymous ? '匿名爱心人士' : (donation.donor?.nickname || donation.donor?.username) }}
              </span>
              <span class="donation-time">{{ formatTime(donation.createdAt) }}</span>
            </div>
            <div class="stream-body">
              <el-tag size="small" :type="donation.donationType === 'time' ? 'primary' : 'success'" class="type-tag">
                {{ donation.donationType === 'time' ? '时间币' : '物品' }}
              </el-tag>
              <span class="donation-amount" v-if="donation.donationType === 'time'">
                捐赠了 <span class="highlight">{{ donation.timeAmount }}</span> 时间币
              </span>
              <span class="donation-amount" v-else>
                捐赠了 <span class="highlight">{{ donation.itemName }}</span>
              </span>
            </div>
            <div class="stream-message" v-if="donation.donorMessage">
              "{{ donation.donorMessage }}"
            </div>
          </div>
          <div class="stream-badge" v-if="index < 3">
            <el-icon color="#fbbf24"><Star /></el-icon>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog 
      v-model="showBeneficiaryDialog" 
      :title="selectedBeneficiary?.name" 
      width="mobile ? '95%' : '600px'"
      :fullscreen="mobile"
      class="beneficiary-dialog"
    >
      <div v-if="selectedBeneficiary" class="dialog-content">
        <div class="dialog-image">
          <el-image
            :src="selectedBeneficiary.imageUrl || getPlaceholderImage('community')"
            fit="cover"
            class="responsive-image"
            :preview-src-list="[selectedBeneficiary.imageUrl || getPlaceholderImage('community')]"
          />
        </div>
        
        <div class="dialog-header-info">
          <h3>{{ selectedBeneficiary.name }}</h3>
          <el-tag :type="getBeneficiaryTypeTag(selectedBeneficiary.type)" size="large">
            {{ getBeneficiaryTypeLabel(selectedBeneficiary.type) }}
          </el-tag>
        </div>
        
        <p class="dialog-description">{{ selectedBeneficiary.description }}</p>
        
        <div class="dialog-section" v-if="selectedBeneficiary.needsDescription">
          <h4>需求说明</h4>
          <div class="needs-box">
            <el-icon color="#e6a23c"><Warning /></el-icon>
            <p>{{ selectedBeneficiary.needsDescription }}</p>
          </div>
        </div>
        
        <div class="dialog-stats">
          <div class="stat-item">
            <span class="value">{{ selectedBeneficiary.totalReceived || 0 }}</span>
            <span class="label">已收到捐赠(时间币)</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="value">{{ selectedBeneficiary.donationCount || 0 }}</span>
            <span class="label">捐赠次数</span>
          </div>
          <div class="stat-divider" v-if="selectedBeneficiary.targetAmount"></div>
          <div class="stat-item" v-if="selectedBeneficiary.targetAmount">
            <span class="value">{{ selectedBeneficiary.targetAmount }}</span>
            <span class="label">目标金额(时间币)</span>
          </div>
        </div>
        
        <div class="dialog-progress" v-if="selectedBeneficiary.targetAmount">
          <div class="progress-info">
            <span>已完成</span>
            <span class="progress-percent">{{ getProgressPercent(selectedBeneficiary.totalReceived, selectedBeneficiary.targetAmount) }}%</span>
          </div>
          <el-progress 
            :percentage="getProgressPercent(selectedBeneficiary.totalReceived, selectedBeneficiary.targetAmount)" 
            :stroke-width="10"
            color="#f56c6c"
          />
        </div>
        
        <div class="dialog-contact" v-if="selectedBeneficiary.contactPerson">
          <h4>联系方式</h4>
          <div class="contact-grid">
            <div class="contact-item" v-if="selectedBeneficiary.contactPerson">
              <el-icon><User /></el-icon>
              <span>{{ selectedBeneficiary.contactPerson }}</span>
            </div>
            <div class="contact-item" v-if="selectedBeneficiary.contactPhone">
              <el-icon><Phone /></el-icon>
              <span>{{ selectedBeneficiary.contactPhone }}</span>
            </div>
            <div class="contact-item" v-if="selectedBeneficiary.address">
              <el-icon><Location /></el-icon>
              <span>{{ selectedBeneficiary.address }}</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showBeneficiaryDialog = false">关闭</el-button>
        <el-button 
          type="primary" 
          size="large"
          v-if="userStore.isLoggedIn"
          @click="goDonateTo(selectedBeneficiary)"
        >
          <el-icon><Heart /></el-icon>
          立即捐赠
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { donationApi } from '@/api'
import { ElMessage } from 'element-plus'
import { 
  Coin, Box, List, UserFilled, Heart, Star, 
  Warning, Timer, ArrowRight, User, Phone, Location
} from '@element-plus/icons-vue'

import DonationSuccess from '@/components/DonationSuccess.vue'
import DonationChart from '@/components/DonationChart.vue'
import DonationRanking from '@/components/DonationRanking.vue'
import LazyImage from '@/components/LazyImage.vue'

import { useBreakpoints } from '@vueuse/core'

const breakpoints = useBreakpoints({
  mobile: 0,
  tablet: 768,
  desktop: 1200
})

const isMobile = breakpoints.smaller('tablet')

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const pageRef = ref(null)
const mobile = ref(false)
const loading = ref(false)
const statsChanged = ref(false)
const streamAnimating = ref(false)

const stats = ref({
  totalTimeDonated: 0,
  totalDonationsCount: 0,
  activeBeneficiariesCount: 0
})

const chartView = ref('pie')
const featuredBeneficiaries = ref([])
const beneficiaries = ref([])
const recentDonations = ref([])
const beneficiaryTypes = ref([])
const selectedType = ref('')

const showBeneficiaryDialog = ref(false)
const selectedBeneficiary = ref(null)

const showSuccessModal = ref(false)
const successDonationInfo = ref({
  amount: 0,
  beneficiary: '',
  message: '',
  totalDonated: 0
})
const rankingInfo = ref(null)

const chartData = ref([
  { name: '孤寡老人', value: 450, color: '#f56c6c' },
  { name: '困境儿童', value: 320, color: '#e6a23c' },
  { name: '残障人士', value: 280, color: '#409eff' },
  { name: '单亲家庭', value: 180, color: '#67c23a' },
  { name: '低收入家庭', value: 120, color: '#909399' },
  { name: '其他', value: 80, color: '#06b6d4' }
])

const rankingData = ref([
  { id: 1, name: '张爱心', amount: 280, badge: '爱心大使', trend: 'up', trendValue: 3, avatar: '' },
  { id: 2, name: '李友善', amount: 220, badge: '', trend: 'same', avatar: '' },
  { id: 3, name: '王热心', amount: 180, badge: '月度之星', trend: 'up', trendValue: 1, avatar: '' },
  { id: 4, name: '陈好人', amount: 150, badge: '', trend: 'down', trendValue: 2, avatar: '' },
  { id: 5, name: '刘真诚', amount: 120, badge: '', trend: 'up', trendValue: 5, avatar: '' },
  { id: 6, name: '周奉献', amount: 100, badge: '', trend: 'same', avatar: '' },
  { id: 7, name: '吴帮助', amount: 85, badge: '', trend: 'up', trendValue: 1, avatar: '' },
  { id: 8, name: '郑关怀', amount: 70, badge: '', trend: 'down', trendValue: 3, avatar: '' }
])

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

function getPlaceholderImage(type) {
  const prompts = {
    charity: 'charity%20volunteer%20helping%20elderly%20people',
    volunteer: 'community%20volunteer%20helping%20others',
    community: 'community%20charity%20support%20program'
  }
  return `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${prompts[type] || 'charity'}&image_size=landscape_16_9`
}

function getProgressColor(amount) {
  if (!amount) return '#e4e7ed'
  if (amount < 20) return '#f56c6c'
  if (amount < 50) return '#e6a23c'
  return '#67c23a'
}

function getProgressPercent(received, target) {
  if (!target) return Math.min(100, (received || 0) * 10)
  return Math.min(100, Math.round(((received || 0) / target) * 100))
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

function checkMobile() {
  mobile.value = window.innerWidth < 768
}

function goDonateTime() {
  router.push('/donate-time')
}

function goDonateItem() {
  router.push('/donate-item')
}

function goDonateTo(beneficiary) {
  if (!userStore.isLoggedIn) {
    router.push({
      path: '/login',
      query: { redirect: `/donate-time?beneficiaryId=${beneficiary.id}&beneficiaryName=${encodeURIComponent(beneficiary.name)}` }
    })
    return
  }
  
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

function scrollToRanking() {
  const el = document.getElementById('ranking')
  if (el) {
    el.scrollIntoView({ behavior: 'smooth' })
  }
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
      streamAnimating.value = false
      await nextTick()
      streamAnimating.value = true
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

async function handleRankingRefresh() {
  await fetchRecentDonations()
  ElMessage.success('数据已刷新')
}

function handleSuccessClose() {
  showSuccessModal.value = false
  fetchStats()
  fetchRecentDonations()
}

function showSuccessDonation(amount, beneficiary, message = '', totalDonated = 0) {
  successDonationInfo.value = {
    amount,
    beneficiary,
    message,
    totalDonated
  }
  
  rankingInfo.value = {
    currentRank: 3,
    userName: userStore.userInfo?.nickname || userStore.userInfo?.username || '我',
    totalAmount: totalDonated || amount,
    rankUp: 2
  }
  
  showSuccessModal.value = true
  statsChanged.value = true
  
  setTimeout(() => {
    statsChanged.value = false
  }, 2000)
}

watch(() => route.hash, (hash) => {
  if (hash === '#ranking') {
    chartView.value = 'ranking'
    nextTick(() => {
      scrollToRanking()
    })
  }
})

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
  
  fetchStats()
  fetchFeaturedBeneficiaries()
  fetchBeneficiaries()
  fetchRecentDonations()
  fetchBeneficiaryTypes()
  
  if (route.hash === '#ranking') {
    chartView.value = 'ranking'
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', checkMobile)
})

defineExpose({
  showSuccessDonation
})
</script>

<style scoped>
.donations-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  container-type: inline-size;
  container-name: donations-page;
}

.page-header {
  background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%);
  border-radius: 16px;
  padding: 30px;
  margin-bottom: 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  overflow: hidden;
  container-type: inline-size;
  container-name: page-header;
}

.page-header::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -10%;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(255,255,255,0.2) 0%, transparent 70%);
  border-radius: 50%;
}

.header-content {
  position: relative;
  z-index: 1;
}

.header-content h1 {
  color: #fff;
  font-size: 32px;
  margin: 0 0 8px 0;
  text-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.header-content p {
  color: rgba(255, 255, 255, 0.9);
  margin: 0;
  font-size: 15px;
}

.header-actions {
  display: flex;
  gap: 12px;
  position: relative;
  z-index: 1;
}

.header-actions .el-button {
  border-radius: 24px;
  padding: 12px 24px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  transition: all 0.3s ease;
}

@media (hover: hover) {
  .header-actions .el-button:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(0,0,0,0.2);
  }
}

.btn-text {
  display: inline;
}

.stats-section {
  margin-bottom: 30px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  border-radius: 12px;
  transition: all 0.3s ease;
  overflow: hidden;
  position: relative;
}

.stat-card::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.stat-card:nth-child(1)::after { background: linear-gradient(90deg, #409eff, #667eea); }
.stat-card:nth-child(2)::after { background: linear-gradient(90deg, #67c23a, #10b981); }
.stat-card:nth-child(3)::after { background: linear-gradient(90deg, #f56c6c, #ec4899); }

@media (hover: hover) {
  .stat-card:hover::after { opacity: 1; }

  .stat-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0,0,0,0.1);
  }
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon.time {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.1) 0%, rgba(102, 126, 234, 0.1) 100%);
  color: #409eff;
}

.stat-icon.count {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.1) 0%, rgba(16, 185, 129, 0.1) 100%);
  color: #67c23a;
}

.stat-icon.people {
  background: linear-gradient(135deg, rgba(245, 108, 108, 0.1) 0%, rgba(236, 72, 153, 0.1) 100%);
  color: #f56c6c;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  transition: all 0.3s ease;
}

.stat-value.animate-up {
  animation: countUp 0.8s ease;
}

@keyframes countUp {
  0% { transform: translateY(0); }
  50% { transform: translateY(-8px); color: #f56c6c; }
  100% { transform: translateY(0); }
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h3 {
  font-size: 20px;
  font-weight: 700;
  margin: 0;
  color: #303133;
  position: relative;
  padding-left: 12px;
}

.section-header h3::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 20px;
  background: linear-gradient(180deg, #f56c6c 0%, #e6a23c 100%);
  border-radius: 2px;
}

.featured-section {
  margin-bottom: 40px;
}

.featured-carousel {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
}

.carousel-item {
  height: 100%;
  background: linear-gradient(135deg, #fff5f5 0%, #fff7e6 100%);
}

.carousel-content {
  display: flex;
  height: 100%;
  padding: 40px;
  gap: 40px;
}

.carousel-content.mobile-layout {
  flex-direction: column;
  padding: 20px;
  gap: 20px;
}

.carousel-image-wrapper {
  flex-shrink: 0;
  width: 45%;
}

.carousel-content.mobile-layout .carousel-image-wrapper {
  width: 100%;
}

.carousel-image {
  width: 100%;
  height: 270px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 8px 24px rgba(0,0,0,0.15);
}

.carousel-content.mobile-layout .carousel-image {
  height: 200px;
}

.responsive-image {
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

.urgent-tag {
  width: fit-content;
  margin-bottom: 16px;
}

.carousel-info h2 {
  font-size: 32px;
  margin: 0 0 8px 0;
  color: #303133;
}

.carousel-info .type {
  font-size: 16px;
  color: #f56c6c;
  margin: 0 0 16px 0;
  font-weight: 500;
}

.carousel-info .description {
  font-size: 15px;
  color: #606266;
  line-height: 1.8;
  margin: 0 0 24px 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.progress-section {
  background: rgba(255,255,255,0.7);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 14px;
}

.progress-label {
  color: #909399;
}

.progress-value {
  color: #f56c6c;
  font-weight: 600;
}

.progress-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.carousel-actions {
  display: flex;
  gap: 12px;
}

.carousel-actions .el-button--primary {
  border-radius: 24px;
  padding: 12px 32px;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(245, 108, 108, 0.3);
}

.beneficiaries-section {
  margin-bottom: 40px;
}

.beneficiary-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.beneficiary-grid.single-column {
  grid-template-columns: 1fr;
}

.beneficiary-card {
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
  container-type: inline-size;
  container-name: beneficiary-card;
}

@media (hover: hover) {
  .beneficiary-card:hover {
    transform: translateY(-8px);
    box-shadow: 0 12px 32px rgba(0,0,0,0.15);
  }
}

.card-image {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.card-image-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

@media (hover: hover) {
  .beneficiary-card:hover .card-image-img {
    transform: scale(1.1);
  }
}

.card-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, transparent 0%, rgba(0,0,0,0.6) 100%);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding-bottom: 20px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

@media (hover: hover) {
  .beneficiary-card:hover .card-overlay {
    opacity: 1;
  }
}

.card-overlay .el-button {
  background: #f56c6c;
  border: none;
  color: #fff;
  border-radius: 20px;
  padding: 8px 20px;
}

.featured-tag, .need-tag {
  position: absolute;
  top: 12px;
}

.featured-tag {
  right: 12px;
}

.need-tag {
  left: 12px;
}

.card-content {
  padding: 16px;
}

.card-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  gap: 10px;
}

.card-header-row h4 {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-content .description {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin: 0 0 12px 0;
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
  margin-bottom: 12px;
  font-size: 13px;
  color: #e6a23c;
}

.card-progress {
  margin-bottom: 12px;
}

.progress-bar-wrapper {
  height: 6px;
  background: #e4e7ed;
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 8px;
}

.progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #f56c6c 0%, #e6a23c 100%);
  border-radius: 3px;
  transition: width 0.8s ease;
}

.progress-stats {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
}

.progress-stats .received {
  color: #f56c6c;
  font-weight: 500;
}

.card-actions {
  display: flex;
  gap: 10px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.chart-section {
  margin-bottom: 40px;
}

.chart-content-wrapper {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.chart-wrapper {
  min-height: 350px;
}

.ranking-wrapper {
  min-height: 400px;
}

.recent-section {
  margin-bottom: 40px;
}

.donation-stream {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.stream-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  position: relative;
  opacity: 0;
  transform: translateY(20px);
  transition: all 0.3s ease;
}

@media (hover: hover) {
  .stream-item:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 20px rgba(0,0,0,0.1);
  }
}

.stream-item.animate-in {
  animation: streamIn 0.5s ease forwards;
}

@keyframes streamIn {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.stream-avatar {
  flex-shrink: 0;
}

.stream-content {
  flex: 1;
  min-width: 0;
}

.stream-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.donor-name {
  font-weight: 600;
  color: #303133;
}

.donation-time {
  font-size: 12px;
  color: #909399;
}

.stream-body {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.type-tag {
  flex-shrink: 0;
}

.donation-amount {
  font-size: 14px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.donation-amount .highlight {
  color: #f56c6c;
  font-weight: 600;
}

.stream-message {
  font-style: italic;
  color: #909399;
  font-size: 13px;
  padding-left: 10px;
  border-left: 2px solid #e6a23c;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.stream-badge {
  position: absolute;
  top: 8px;
  right: 8px;
}

.dialog-content {
  max-height: 70vh;
  overflow-y: auto;
}

.dialog-image {
  margin: -20px -20px 20px -20px;
  height: 220px;
  overflow: hidden;
  border-radius: 0 0 16px 16px;
}

.dialog-header-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.dialog-header-info h3 {
  font-size: 22px;
  margin: 0;
}

.dialog-description {
  color: #606266;
  line-height: 1.8;
  margin-bottom: 20px;
  font-size: 15px;
}

.dialog-section {
  margin-bottom: 20px;
}

.dialog-section h4 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #303133;
}

.needs-box {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 16px;
  background: #fff7e6;
  border-radius: 12px;
}

.needs-box p {
  margin: 0;
  color: #e6a23c;
  line-height: 1.6;
}

.dialog-stats {
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: 20px;
  background: linear-gradient(135deg, #fff5f5 0%, #fff7e6 100%);
  border-radius: 12px;
  margin-bottom: 20px;
}

.dialog-stats .stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.dialog-stats .stat-item .value {
  font-size: 28px;
  font-weight: 700;
  color: #f56c6c;
}

.dialog-stats .stat-item .label {
  font-size: 13px;
  color: #909399;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: #ebeef5;
}

.dialog-progress {
  margin-bottom: 20px;
}

.dialog-progress .progress-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.dialog-progress .progress-percent {
  color: #f56c6c;
  font-weight: 600;
}

.dialog-contact {
  margin-top: 20px;
}

.contact-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  color: #606266;
}

@container donations-page (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 20px;
    padding: 20px;
    text-align: center;
  }
  
  .header-content h1 {
    font-size: 24px;
  }
  
  .header-actions {
    width: 100%;
    justify-content: center;
  }
  
  .header-actions .el-button {
    flex: 1;
    justify-content: center;
  }
  
  .btn-text {
    display: none;
  }
  
  .beneficiary-grid {
    grid-template-columns: 1fr;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .section-header .header-actions {
    width: 100%;
    justify-content: flex-start;
  }
  
  .chart-content-wrapper {
    padding: 16px;
  }
  
  .donation-stream {
    grid-template-columns: 1fr;
  }
}

@container page-header (max-width: 500px) {
  .header-content h1 {
    font-size: 20px;
  }
}

@container beneficiary-card (max-width: 320px) {
  .card-image {
    height: 150px;
  }
  
  .card-header-row h4 {
    font-size: 16px;
  }
  
  .card-header-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}

@media (max-width: 768px) {
  .donations-page {
    padding: 12px;
  }
  
  .featured-carousel {
    height: auto !important;
  }
  
  .carousel-image {
    height: 180px;
  }
  
  .carousel-info h2 {
    font-size: 24px;
  }
  
  .carousel-actions {
    flex-direction: column;
  }
  
  .carousel-actions .el-button {
    width: 100%;
    justify-content: center;
  }
  
  .dialog-content {
    max-height: none;
  }
  
  .dialog-stats {
    flex-wrap: wrap;
    gap: 20px;
  }
  
  .stat-divider {
    display: none;
  }
}

@media (max-width: 480px) {
  .carousel-info h2 {
    font-size: 20px;
  }
  
  .stat-value {
    font-size: 22px;
  }
}
</style>
