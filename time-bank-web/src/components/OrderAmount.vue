<template>
  <div class="order-amount">
    <div class="amount-header">
      <span class="amount-label">{{ label }}</span>
    </div>
    <div class="amount-value-wrapper">
      <span class="amount-prefix" v-if="showPrefix">{{ prefix }}</span>
      <span class="amount-value" :style="{ color: valueColor }">
        {{ formattedAmount }}
      </span>
      <span class="amount-unit">{{ unit }}</span>
    </div>
    <div v-if="hint" class="amount-hint">
      <el-icon :size="12" :color="hintColor">
        <component :is="hintIconComponent" />
      </el-icon>
      <span>{{ hint }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed, markRaw } from 'vue'
import { CircleCheck, Warning, Clock } from '@element-plus/icons-vue'

const hintIconMap = {
  success: CircleCheck,
  warning: Warning,
  info: Clock
}

const props = defineProps({
  amount: {
    type: [Number, String],
    required: true
  },
  label: {
    type: String,
    default: '金额'
  },
  unit: {
    type: String,
    default: '小时'
  },
  isIncome: {
    type: Boolean,
    default: false
  },
  showPrefix: {
    type: Boolean,
    default: true
  },
  hint: {
    type: String,
    default: ''
  },
  hintType: {
    type: String,
    default: 'info'
  },
  decimalPlaces: {
    type: Number,
    default: 1
  }
})

const formattedAmount = computed(() => {
  const num = Number(props.amount)
  return isNaN(num) ? '0' : num.toFixed(props.decimalPlaces)
})

const prefix = computed(() => {
  return props.isIncome ? '+' : ''
})

const valueColor = computed(() => {
  return props.isIncome ? '#67c23a' : '#f56c6c'
})

const hintColor = computed(() => {
  const colorMap = {
    success: '#67c23a',
    warning: '#f56c6c',
    info: '#909399'
  }
  return colorMap[props.hintType] || '#909399'
})

const hintIconComponent = computed(() => {
  return markRaw(hintIconMap[props.hintType] || Clock)
})
</script>

<style scoped>
.order-amount {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  padding: 16px 20px;
  background: linear-gradient(135deg, #fafafa 0%, #f5f7fa 100%);
  border-radius: 12px;
  min-width: 130px;
  border: 1px solid #e4e7ed;
}

.amount-header {
  margin-bottom: 8px;
}

.amount-label {
  font-size: 13px;
  color: #909399;
}

.amount-value-wrapper {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.amount-prefix {
  font-size: 18px;
  font-weight: 600;
}

.amount-value {
  font-size: 28px;
  font-weight: 700;
  letter-spacing: -0.5px;
}

.amount-unit {
  font-size: 13px;
  color: #909399;
  margin-left: 2px;
}

.amount-hint {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 10px;
  padding: 6px 10px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 4px;
  font-size: 12px;
  color: #909399;
}
</style>
