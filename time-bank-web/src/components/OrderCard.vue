<template>
  <el-card class="order-card" shadow="hover">
    <div class="order-header">
      <div class="header-left">
        <el-icon :size="16" :color="headerIconColor">
          <component :is="headerIcon" />
        </el-icon>
        <span class="header-title">{{ headerTitle }}</span>
      </div>
      <div class="header-right">
        <span class="order-id">订单号：{{ order.id }}</span>
        <order-status-tag :status="order.status" show-icon />
      </div>
    </div>
    
    <div class="order-content">
      <div class="order-info">
        <h4 class="service-title">{{ order.serviceTitle }}</h4>
        
        <div class="info-rows">
          <div class="info-row">
            <el-icon :size="14" color="#909399"><User /></el-icon>
            <span class="info-label">{{ counterpartyLabel }}：</span>
            <span class="info-value">{{ counterpartyName }}</span>
          </div>
          
          <div v-if="order.serviceDate" class="info-row">
            <el-icon :size="14" color="#909399"><Calendar /></el-icon>
            <span class="info-label">服务时间：</span>
            <span class="info-value">{{ formatDate(order.serviceDate) }}</span>
          </div>
          
          <div v-if="order.serviceLocation" class="info-row">
            <el-icon :size="14" color="#909399"><Location /></el-icon>
            <span class="info-label">服务地点：</span>
            <span class="info-value">{{ order.serviceLocation }}</span>
          </div>
          
          <div v-if="isConsumer && order.status === 'accepted'" class="info-row progress-row">
            <el-icon :size="14" color="#409eff"><Loading /></el-icon>
            <span class="info-label">服务进度：</span>
            <el-progress 
              :percentage="progressPercentage" 
              :status="progressStatus"
              :stroke-width="8"
              style="width: 150px"
            />
          </div>
          
          <div v-if="order.providerRating !== null || order.consumerRating !== null" class="rating-section">
            <el-divider />
            <div class="rating-info">
              <template v-if="isConsumer && order.providerRating">
                <span class="rating-label">我的评价：</span>
                <el-rate :model-value="order.providerRating" disabled />
                <span v-if="order.providerComment" class="rating-text">「{{ order.providerComment }}」</span>
              </template>
              <template v-else-if="!isConsumer && order.consumerRating">
                <span class="rating-label">购买者评价：</span>
                <el-rate :model-value="order.consumerRating" disabled />
                <span v-if="order.consumerComment" class="rating-text">「{{ order.consumerComment }}」</span>
              </template>
            </div>
          </div>
        </div>
      </div>
      
      <div class="order-amount">
        <div class="amount-label">{{ amountLabel }}</div>
        <div class="amount-value">
          <span :class="amountClass">{{ order.timeAmount }}</span>
          <span class="amount-unit">小时</span>
        </div>
        <div v-if="isProvider" class="amount-hint">
          <el-icon :size="12" color="#67c23a"><CircleCheck /></el-icon>
          <span>完成后获得</span>
        </div>
        <div v-else class="amount-hint">
          <el-icon :size="12" color="#f56c6c"><Warning /></el-icon>
          <span>完成后支付</span>
        </div>
      </div>
    </div>
    
    <div v-if="actions.length > 0" class="order-actions">
      <el-button
        v-for="action in actions"
        :key="action.key"
        :type="action.type"
        size="small"
        :plain="action.plain"
        @click="$emit('action', { key: action.key, order })"
      >
        {{ action.label }}
      </el-button>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { 
  ShoppingCart, Sell, User, Calendar, Location, Loading, 
  CircleCheck, Warning, ArrowRight
} from '@element-plus/icons-vue'
import OrderStatusTag from './OrderStatusTag.vue'

const props = defineProps({
  order: {
    type: Object,
    required: true
  },
  orderType: {
    type: String,
    default: 'consumer'
  },
  actions: {
    type: Array,
    default: () => []
  }
})

defineEmits(['action'])

const isConsumer = computed(() => props.orderType === 'consumer')

const headerIcon = computed(() => isConsumer.value ? ShoppingCart : Sell)
const headerIconColor = computed(() => isConsumer.value ? '#409eff' : '#67c23a')
const headerTitle = computed(() => isConsumer.value ? '我购买的服务' : '我提供的服务')

const counterpartyName = computed(() => {
  return isConsumer.value ? props.order.providerName : props.order.consumerName
})

const counterpartyLabel = computed(() => {
  return isConsumer.value ? '服务者' : '购买者'
})

const amountLabel = computed(() => {
  return isConsumer.value ? '支付金额' : '获得收益'
})

const amountClass = computed(() => {
  return isConsumer.value ? 'amount-negative' : 'amount-positive'
})

const progressPercentage = computed(() => {
  if (props.order.status === 'accepted') return 50
  if (props.order.status === 'completed') return 100
  return 0
})

const progressStatus = computed(() => {
  if (props.order.status === 'completed') return 'success'
  if (props.order.status === 'accepted') return ''
  return 'exception'
})

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}
</script>

<style scoped>
.order-card {
  border-radius: 12px;
  transition: all 0.3s;
}

.order-card:hover {
  transform: translateY(-2px);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  margin-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.order-id {
  color: #909399;
  font-size: 13px;
}

.order-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
}

.order-info {
  flex: 1;
}

.service-title {
  margin: 0 0 16px;
  font-size: 17px;
  font-weight: 600;
  color: #303133;
}

.info-rows {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.progress-row {
  margin-top: 8px;
}

.info-label {
  color: #909399;
}

.info-value {
  color: #606266;
}

.rating-section {
  margin-top: 8px;
}

.rating-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  flex-wrap: wrap;
}

.rating-label {
  color: #909399;
}

.rating-text {
  color: #606266;
  font-style: italic;
}

.order-amount {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  min-width: 120px;
}

.amount-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}

.amount-value {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.amount-positive {
  font-size: 24px;
  font-weight: 700;
  color: #67c23a;
}

.amount-negative {
  font-size: 24px;
  font-weight: 700;
  color: #f56c6c;
}

.amount-unit {
  font-size: 13px;
  color: #909399;
}

.amount-hint {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}
</style>
