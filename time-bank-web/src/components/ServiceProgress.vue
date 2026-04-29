<template>
  <div class="service-progress">
    <div class="progress-header">
      <el-icon :size="14" color="#409eff"><Loading /></el-icon>
      <span class="progress-label">服务进度：</span>
    </div>
    <div class="progress-content">
      <div class="progress-steps">
        <div 
          v-for="step in steps" 
          :key="step.key"
          class="step-item"
          :class="{
            'step-completed': step.status === 'completed',
            'step-active': step.status === 'active',
            'step-pending': step.status === 'pending'
          }"
        >
          <div class="step-icon">
            <el-icon v-if="step.status === 'completed'" :size="16"><CircleCheck /></el-icon>
            <span v-else>{{ step.index }}</span>
          </div>
          <span class="step-label">{{ step.label }}</span>
          <div v-if="!step.isLast" class="step-connector"></div>
        </div>
      </div>
      <div class="progress-bar-wrapper">
        <el-progress 
          :percentage="percentage" 
          :status="statusType"
          :stroke-width="10"
          :text-inside="false"
          style="width: 100%"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Loading, CircleCheck } from '@element-plus/icons-vue'

const props = defineProps({
  percentage: {
    type: Number,
    default: 0
  },
  statusType: {
    type: String,
    default: ''
  },
  status: {
    type: String,
    default: 'pending'
  }
})

const STEP_CONFIG = [
  { key: 'pending', label: '待确认' },
  { key: 'accepted', label: '进行中' },
  { key: 'completed', label: '已完成' }
]

const steps = computed(() => {
  const currentIndex = STEP_CONFIG.findIndex(s => s.key === props.status)
  const effectiveIndex = currentIndex >= 0 ? currentIndex : 0

  return STEP_CONFIG.map((step, index) => {
    let status = 'pending'
    if (index < effectiveIndex) {
      status = 'completed'
    } else if (index === effectiveIndex) {
      status = 'active'
    }

    return {
      ...step,
      index: index + 1,
      status,
      isLast: index === STEP_CONFIG.length - 1
    }
  })
})
</script>

<style scoped>
.service-progress {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 12px;
  background: linear-gradient(135deg, #ecf5ff 0%, #f0f9ff 100%);
  border-radius: 8px;
  border: 1px solid #b3d8ff;
}

.progress-header {
  display: flex;
  align-items: center;
  gap: 6px;
}

.progress-label {
  font-size: 13px;
  font-weight: 500;
  color: #409eff;
}

.progress-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.progress-steps {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
}

.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  position: relative;
  z-index: 1;
}

.step-icon {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  background: #e4e7ed;
  color: #909399;
  border: 2px solid #e4e7ed;
  transition: all 0.3s;
}

.step-item.step-completed .step-icon {
  background: #67c23a;
  border-color: #67c23a;
  color: #fff;
}

.step-item.step-active .step-icon {
  background: #409eff;
  border-color: #409eff;
  color: #fff;
  animation: pulse 1.5s ease-in-out infinite;
}

.step-label {
  font-size: 12px;
  color: #909399;
  transition: color 0.3s;
}

.step-item.step-completed .step-label,
.step-item.step-active .step-label {
  color: #303133;
  font-weight: 500;
}

.step-connector {
  position: absolute;
  left: 50%;
  top: 14px;
  width: calc(100% - 28px);
  height: 2px;
  background: #e4e7ed;
  z-index: 0;
}

.step-item.step-completed .step-connector {
  background: linear-gradient(90deg, #67c23a, #409eff);
}

.progress-bar-wrapper {
  width: 100%;
}

@keyframes pulse {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(64, 158, 255, 0.4);
  }
  50% {
    box-shadow: 0 0 0 6px rgba(64, 158, 255, 0);
  }
}
</style>
