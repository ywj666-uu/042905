<template>
  <el-card class="service-card" shadow="hover" @click="goToDetail">
    <template #header>
      <div class="card-header">
        <span class="service-title">{{ service.title }}</span>
        <el-tag :type="getCategoryTagType(service.category)" size="small">
          {{ service.category }}
        </el-tag>
      </div>
    </template>
    <div class="service-content">
      <p class="service-desc">{{ service.description || '暂无描述' }}</p>
      <div class="service-info">
        <div class="info-item">
          <el-icon><Location /></el-icon>
          <span>{{ service.location || '不限地区' }}</span>
        </div>
        <div class="info-item">
          <el-icon><View /></el-icon>
          <span>{{ service.viewCount || 0 }} 次浏览</span>
        </div>
      </div>
    </div>
    <template #footer>
      <div class="card-footer">
        <div class="provider-info">
          <el-avatar :size="24">{{ service.providerName?.charAt(0) }}</el-avatar>
          <span class="provider-name">{{ service.providerName }}</span>
        </div>
        <div class="price-info">
          <span class="price-label">价格：</span>
          <span class="price-value">{{ service.timePrice }}</span>
          <span class="price-unit">小时</span>
        </div>
      </div>
    </template>
  </el-card>
</template>

<script setup>
import { useRouter } from 'vue-router'

const props = defineProps({
  service: {
    type: Object,
    required: true
  }
})

const router = useRouter()

function getCategoryTagType(category) {
  const typeMap = {
    '代购跑腿': 'success',
    '陪伴服务': 'warning',
    '技能教学': 'primary',
    '日常帮助': 'info',
    '其他服务': ''
  }
  return typeMap[category] || ''
}

function goToDetail() {
  router.push(`/services/${props.service.id}`)
}
</script>

<style scoped>
.service-card {
  cursor: pointer;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.service-card :deep(.el-card__body) {
  flex: 1;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.service-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.service-desc {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 15px;
}

.service-info {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 13px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
}

.provider-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.provider-name {
  font-size: 13px;
  color: #606266;
}

.price-info {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.price-label {
  font-size: 13px;
  color: #909399;
}

.price-value {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.price-unit {
  font-size: 12px;
  color: #909399;
}
</style>
