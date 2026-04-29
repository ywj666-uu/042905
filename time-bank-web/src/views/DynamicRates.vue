<template>
  <div class="dynamic-rates-page">
    <div class="page-header">
      <div class="header-content">
        <h1>动态时间价值</h1>
        <p>根据供需关系、时间时段、天气情况自动调整服务的基础汇率</p>
      </div>
    </div>
    
    <div class="info-cards">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="info-card">
            <div class="card-icon blue">
              <el-icon :size="32"><Coin /></el-icon>
            </div>
            <div class="card-content">
              <span class="label">基础汇率</span>
              <span class="value">1.0 时间币</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="info-card">
            <div class="card-icon green">
              <el-icon :size="32"><TrendCharts /></el-icon>
            </div>
            <div class="card-content">
              <span class="label">最小汇率</span>
              <span class="value">0.5 时间币</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="info-card">
            <div class="card-icon red">
              <el-icon :size="32"><Warning /></el-icon>
            </div>
            <div class="card-content">
              <span class="label">最大汇率</span>
              <span class="value">3.0 时间币</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <div class="rate-section">
      <h3>当前分类汇率</h3>
      <div class="category-rates">
        <el-card 
          v-for="category in categories" 
          :key="category.value"
          class="category-card"
          :class="{ 'highlight': selectedCategory === category.value }"
          @click="selectCategory(category.value)"
        >
          <div class="category-header">
            <el-icon :size="24" :color="category.color">
              <component :is="category.icon" />
            </el-icon>
            <span class="category-name">{{ category.label }}</span>
          </div>
          <div class="rate-info">
            <span class="rate-value">{{ getCategoryRate(category.value) }}</span>
            <span class="rate-label">时间币/小时</span>
          </div>
          <div class="rate-trend" v-if="getCategoryRate(category.value) > 1">
            <el-tag type="danger" size="small">
              <el-icon><TrendCharts /></el-icon> 上涨
            </el-tag>
          </div>
        </el-card>
      </div>
    </div>
    
    <div class="factors-section">
      <h3>影响汇率的因素</h3>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="factor-card">
            <template #header>
              <div class="card-header">
                <el-icon color="#409eff"><Timer /></el-icon>
                <span>时间时段</span>
              </div>
            </template>
            <ul class="factor-list">
              <li><el-icon><Check /></el-icon> 高峰时段(8:00-10:00, 17:00-19:00) 汇率上涨 50%</li>
              <li><el-icon><Check /></el-icon> 周末及节假日汇率上涨 30%</li>
              <li><el-icon><Check /></el-icon> 凌晨时段(0:00-6:00)汇率下降 30%</li>
            </ul>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="factor-card">
            <template #header>
              <div class="card-header">
                <el-icon color="#e6a23c"><Share /></el-icon>
                <span>供需关系</span>
              </div>
            </template>
            <ul class="factor-list">
              <li><el-icon><Check /></el-icon> 供需比 < 0.5 时汇率上涨 100%</li>
              <li><el-icon><Check /></el-icon> 供需比 < 1.0 时汇率上涨 50%</li>
              <li><el-icon><Check /></el-icon> 供需比 > 3.0 时汇率下降 30%</li>
            </ul>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="factor-card">
            <template #header>
              <div class="card-header">
                <el-icon color="#f56c6c"><Cloudy /></el-icon>
                <span>天气情况</span>
              </div>
            </template>
            <ul class="factor-list">
              <li><el-icon><Check /></el-icon> 暴雨/暴雪天气汇率上涨 100%</li>
              <li><el-icon><Check /></el-icon> 高温(>35°C)/低温(<0°C)汇率上涨 50%</li>
              <li><el-icon><Check /></el-icon> 恶劣天气下代购服务优先调整</li>
            </ul>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <div class="logs-section">
      <h3>汇率调整日志</h3>
      <el-table :data="rateLogs" v-loading="loading" style="width: 100%">
        <el-table-column prop="category" label="服务分类" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ row.category || '通用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="oldRate" label="调整前汇率" width="120">
          <template #default="{ row }">
            <span class="old-rate">{{ row.oldRate }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="newRate" label="调整后汇率" width="120">
          <template #default="{ row }">
            <span :class="row.newRate > row.oldRate ? 'rate-up' : 'rate-down'">
              {{ row.newRate }}
              <el-icon v-if="row.newRate > row.oldRate"><CaretTop /></el-icon>
              <el-icon v-else-if="row.newRate < row.oldRate"><CaretBottom /></el-icon>
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="调整原因" />
        <el-table-column prop="triggerType" label="触发方式" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="getTriggerType(row.triggerType)">
              {{ getTriggerTypeLabel(row.triggerType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="调整时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, markRaw } from 'vue'
import { dynamicRateApi } from '@/api'
import { 
  Coin, TrendCharts, Warning, Timer, Share, Cloudy,
  Check, CaretTop, CaretBottom, Service, ShoppingCart, 
  Location, UserFilled, Reading
} from '@element-plus/icons-vue'

const loading = ref(false)
const selectedCategory = ref(null)
const rateLogs = ref([])
const categoryRates = ref({})

const categories = [
  { value: '快递', label: '代取快递', icon: markRaw(Service), color: '#409eff' },
  { value: '家政', label: '家政服务', icon: markRaw(ShoppingCart), color: '#67c23a' },
  { value: '代购', label: '代购服务', icon: markRaw(ShoppingCart), color: '#e6a23c' },
  { value: '陪伴', label: '陪伴服务', icon: markRaw(UserFilled), color: '#f56c6c' },
  { value: '教学', label: '技能教学', icon: markRaw(Reading), color: '#909399' },
  { value: '其他', label: '其他服务', icon: markRaw(Location), color: '#06b6d4' }
]

function getCategoryRate(category) {
  return categoryRates.value[category] || 1.0
}

async function selectCategory(category) {
  selectedCategory.value = category
  try {
    const res = await dynamicRateApi.getCurrent(category)
    if (res.data.success) {
      categoryRates.value[category] = res.data.data.currentRate
    }
  } catch (error) {
    console.error('获取分类汇率失败:', error)
  }
}

function getTriggerType(type) {
  const map = {
    schedule: 'primary',
    demand: 'warning',
    weather: 'danger'
  }
  return map[type] || 'info'
}

function getTriggerTypeLabel(type) {
  const map = {
    schedule: '定时',
    demand: '供需',
    weather: '天气'
  }
  return map[type] || '未知'
}

function formatTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleString('zh-CN')
}

async function fetchRateLogs() {
  loading.value = true
  try {
    const res = await dynamicRateApi.getLogs(20)
    if (res.data.success) {
      rateLogs.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取汇率日志失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchRateLogs()
})
</script>

<style scoped>
.dynamic-rates-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  background: linear-gradient(135deg, #06b6d4 0%, #10b981 100%);
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 30px;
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

.info-cards {
  margin-bottom: 30px;
}

.info-card {
  display: flex;
  align-items: center;
  gap: 15px;
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.card-icon.blue {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.card-icon.green {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.card-icon.red {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.card-content {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.card-content .label {
  font-size: 14px;
  color: #909399;
}

.card-content .value {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.rate-section {
  margin-bottom: 30px;
}

.rate-section h3,
.factors-section h3,
.logs-section h3 {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 20px 0;
  color: #303133;
}

.category-rates {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 15px;
}

.category-card {
  cursor: pointer;
  transition: all 0.3s;
}

.category-card:hover,
.category-card.highlight {
  border-color: #409eff;
  box-shadow: 0 0 15px rgba(64, 158, 255, 0.2);
}

.category-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
}

.category-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.rate-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
  margin-bottom: 10px;
}

.rate-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}

.rate-label {
  font-size: 12px;
  color: #909399;
}

.rate-trend {
  display: flex;
  align-items: center;
  gap: 5px;
}

.factors-section {
  margin-bottom: 30px;
}

.factor-card {
  height: 100%;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.factor-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.factor-list li {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
  border-bottom: 1px solid #ebeef5;
}

.factor-list li:last-child {
  border-bottom: none;
}

.factor-list li .el-icon {
  color: #67c23a;
  flex-shrink: 0;
  margin-top: 2px;
}

.logs-section {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.old-rate {
  color: #909399;
  text-decoration: line-through;
}

.rate-up {
  color: #f56c6c;
  font-weight: bold;
}

.rate-down {
  color: #67c23a;
  font-weight: bold;
}
</style>
