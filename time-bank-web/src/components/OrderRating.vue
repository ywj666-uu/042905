<template>
  <div class="order-rating">
    <div class="rating-header">
      <el-icon :size="14" color="#e6a23c"><Star /></el-icon>
      <span class="rating-title">{{ label }}</span>
    </div>
    <div class="rating-content">
      <div class="rating-display">
        <el-rate 
          :model-value="rating" 
          :max="5"
          :colors="ratingColors"
          disabled
          :texts="ratingTexts"
          :show-text="showText"
          class="rating-star"
        />
        <span v-if="showValue" class="rating-value">
          {{ rating }}分
        </span>
      </div>
      <div v-if="comment" class="rating-comment">
        <el-icon :size="12" color="#909399"><ChatDotRound /></el-icon>
        <span class="comment-text">「{{ comment }}」</span>
      </div>
      <div v-if="showPrompt && !rating" class="rating-prompt">
        <el-tag type="warning" effect="plain" size="small">
          <el-icon :size="12"><Warning /></el-icon>
          待评价
        </el-tag>
      </div>
    </div>
  </div>
</template>

<script setup>
import { Star, ChatDotRound, Warning } from '@element-plus/icons-vue'

const props = defineProps({
  rating: {
    type: Number,
    default: null
  },
  comment: {
    type: String,
    default: ''
  },
  label: {
    type: String,
    default: '评价'
  },
  showValue: {
    type: Boolean,
    default: false
  },
  showText: {
    type: Boolean,
    default: false
  },
  showPrompt: {
    type: Boolean,
    default: false
  }
})

const ratingColors = ['#f56c6c', '#e6a23c', '#e6a23c', '#67c23a', '#67c23a']
const ratingTexts = ['极差', '失望', '一般', '满意', '惊喜']
</script>

<style scoped>
.order-rating {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px;
  background: linear-gradient(135deg, #fdf6ec 0%, #faf5eb 100%);
  border-radius: 8px;
  border: 1px solid #f5dab1;
}

.rating-header {
  display: flex;
  align-items: center;
  gap: 6px;
}

.rating-title {
  font-size: 13px;
  font-weight: 500;
  color: #e6a23c;
}

.rating-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.rating-display {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rating-star {
  display: flex;
  align-items: center;
}

.rating-value {
  font-size: 14px;
  font-weight: 600;
  color: #e6a23c;
  margin-left: 4px;
}

.rating-comment {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  padding: 8px 12px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 6px;
  border-left: 3px solid #e6a23c;
}

.comment-text {
  font-size: 13px;
  color: #606266;
  font-style: italic;
  line-height: 1.5;
}

.rating-prompt {
  display: flex;
  align-items: center;
}

.rating-prompt :deep(.el-tag) {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
