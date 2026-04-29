<template>
  <div class="order-header">
    <div class="header-left">
      <div 
        class="header-icon-wrapper"
        :style="{ background: iconBgColor }"
      >
        <el-icon :size="18" :color="iconColor">
          <component :is="iconComponent" />
        </el-icon>
      </div>
      <div class="header-text">
        <span class="header-title">{{ title }}</span>
        <span v-if="subtitle" class="header-subtitle">{{ subtitle }}</span>
      </div>
    </div>
    <div class="header-right">
      <div v-if="showOrderId" class="order-id-wrapper">
        <el-icon :size="12" color="#909399"><Document /></el-icon>
        <span class="order-id">{{ orderId }}</span>
      </div>
      <slot name="status">
        <order-status-tag v-if="status" :status="status" show-icon />
      </slot>
    </div>
  </div>
</template>

<script setup>
import { computed, markRaw } from 'vue'
import { ShoppingCart, Sell, Document } from '@element-plus/icons-vue'
import OrderStatusTag from './OrderStatusTag.vue'

const iconMap = {
  consumer: ShoppingCart,
  provider: Sell
}

const props = defineProps({
  orderType: {
    type: String,
    default: 'consumer'
  },
  title: {
    type: String,
    default: ''
  },
  subtitle: {
    type: String,
    default: ''
  },
  orderId: {
    type: [String, Number],
    default: ''
  },
  status: {
    type: String,
    default: ''
  },
  showOrderId: {
    type: Boolean,
    default: true
  }
})

const iconComponent = computed(() => {
  return markRaw(iconMap[props.orderType] || Document)
})

const iconColor = computed(() => {
  return props.orderType === 'consumer' ? '#409eff' : '#67c23a'
})

const iconBgColor = computed(() => {
  return props.orderType === 'consumer' ? 'rgba(64, 158, 255, 0.1)' : 'rgba(103, 194, 58, 0.1)'
})
</script>

<style scoped>
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-icon-wrapper {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.header-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.header-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.header-subtitle {
  font-size: 12px;
  color: #909399;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.order-id-wrapper {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.order-id {
  font-size: 13px;
  color: #909399;
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', monospace;
}
</style>
