<template>
  <el-tag :type="type" :size="size" effect="light">
    <el-icon v-if="showIcon" class="status-icon">
      <component :is="iconComponent" />
    </el-icon>
    <span>{{ text }}</span>
  </el-tag>
</template>

<script setup>
import { computed, markRaw } from 'vue'
import { Clock, Loading, CircleCheck, Close, QuestionFilled } from '@element-plus/icons-vue'

const props = defineProps({
  status: {
    type: String,
    required: true
  },
  showIcon: {
    type: Boolean,
    default: false
  },
  size: {
    type: String,
    default: 'default'
  }
})

const STATUS_CONFIG = {
  pending: { text: '待确认', type: 'warning', icon: 'Clock' },
  accepted: { text: '进行中', type: 'primary', icon: 'Loading' },
  completed: { text: '已完成', type: 'success', icon: 'CircleCheck' },
  cancelled: { text: '已取消', type: 'info', icon: 'Close' }
}

const iconMap = {
  Clock,
  Loading,
  CircleCheck,
  Close,
  QuestionFilled
}

const config = computed(() => {
  return STATUS_CONFIG[props.status] || { text: props.status, type: 'info', icon: 'QuestionFilled' }
})

const text = computed(() => config.value.text)
const type = computed(() => config.value.type)
const iconComponent = computed(() => markRaw(iconMap[config.value.icon] || QuestionFilled))
</script>

<style scoped>
.status-icon {
  margin-right: 4px;
  vertical-align: middle;
}
</style>
