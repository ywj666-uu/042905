<template>
  <div class="order-info-row">
    <el-icon :size="iconSize" :color="iconColor">
      <component :is="iconComponent" />
    </el-icon>
    <span class="info-label">{{ label }}：</span>
    <slot>
      <span class="info-value" v-if="value">{{ value }}</span>
      <span class="info-placeholder" v-else>{{ placeholder }}</span>
    </slot>
  </div>
</template>

<script setup>
import { computed, markRaw } from 'vue'
import {
  User, Calendar, Location, Phone, Message,
  Clock, Document, Money, Wallet
} from '@element-plus/icons-vue'

const iconMap = {
  user: User,
  calendar: Calendar,
  location: Location,
  phone: Phone,
  message: Message,
  clock: Clock,
  document: Document,
  money: Money,
  wallet: Wallet
}

const props = defineProps({
  icon: {
    type: String,
    default: 'document'
  },
  iconSize: {
    type: Number,
    default: 14
  },
  iconColor: {
    type: String,
    default: '#909399'
  },
  label: {
    type: String,
    required: true
  },
  value: {
    type: [String, Number],
    default: ''
  },
  placeholder: {
    type: String,
    default: '暂无'
  }
})

const iconComponent = computed(() => {
  return markRaw(iconMap[props.icon] || Document)
})
</script>

<style scoped>
.order-info-row {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.info-label {
  color: #909399;
  flex-shrink: 0;
}

.info-value {
  color: #606266;
}

.info-placeholder {
  color: #c0c4cc;
  font-style: italic;
}
</style>
