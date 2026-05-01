<template>
  <div class="ranking-container">
    <div class="ranking-header" v-if="showHeader">
      <div class="header-left">
        <el-icon :size="24" color="#e6a23c"><Trophy /></el-icon>
        <span class="title">{{ title }}</span>
      </div>
      <div class="header-right" v-if="showRefresh">
        <el-button 
          type="primary" 
          text 
          :loading="isRefreshing" 
          @click="handleRefresh"
        >
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>
    
    <div class="top-three" v-if="hasTopThree">
      <div class="top-item second" :class="{ 'animate-in': animateTopThree }" @click="handleItemClick(topThree[1])">
        <div class="rank-badge silver">2</div>
        <div class="avatar-wrapper">
          <el-avatar :size="50" :src="topThree[1]?.avatar">
            {{ topThree[1]?.name?.charAt(0) || '用' }}
          </el-avatar>
          <div class="crown" v-if="topThree[1]?.trend === 'up'">
            <el-icon color="#67c23c"><TrendCharts /></el-icon>
          </div>
        </div>
        <div class="info">
          <span class="name">{{ topThree[1]?.name }}</span>
          <span class="amount">{{ topThree[1]?.amount }} 时间币</span>
        </div>
        <div class="platform silver-platform"></div>
      </div>
      
      <div class="top-item first" :class="{ 'animate-in': animateTopThree }" @click="handleItemClick(topThree[0])">
        <div class="rank-badge gold">1</div>
        <div class="avatar-wrapper">
          <div class="star-decoration">
            <span v-for="i in 3" :key="i" class="star">★</span>
          </div>
          <el-avatar :size="65" :src="topThree[0]?.avatar">
            {{ topThree[0]?.name?.charAt(0) || '用' }}
          </el-avatar>
          <div class="crown-wrapper">
            <div class="crown-icon">👑</div>
          </div>
        </div>
        <div class="info">
          <span class="name">{{ topThree[0]?.name }}</span>
          <span class="amount">{{ topThree[0]?.amount }} 时间币</span>
        </div>
        <div class="platform gold-platform"></div>
      </div>
      
      <div class="top-item third" :class="{ 'animate-in': animateTopThree }" @click="handleItemClick(topThree[2])">
        <div class="rank-badge bronze">3</div>
        <div class="avatar-wrapper">
          <el-avatar :size="45" :src="topThree[2]?.avatar">
            {{ topThree[2]?.name?.charAt(0) || '用' }}
          </el-avatar>
        </div>
        <div class="info">
          <span class="name">{{ topThree[2]?.name }}</span>
          <span class="amount">{{ topThree[2]?.amount }} 时间币</span>
        </div>
        <div class="platform bronze-platform"></div>
      </div>
    </div>
    
    <div class="ranking-list" v-loading="loading">
      <div
        v-for="(item, index) in rankingList"
        :key="item.id || index"
        class="ranking-item"
        :class="{ 
          'animate-in': animateList, 
          'is-highlighted': item.isHighlighted,
          'is-up': item.trend === 'up',
          'is-down': item.trend === 'down'
        }"
        :style="{ animationDelay: `${index * 50}ms` }"
        @click="handleItemClick(item)"
      >
        <div class="rank-num">
          <span 
            v-if="index + 4 <= 3" 
            class="rank-badge-small"
            :class="getRankClass(index + 4)"
          >
            {{ index + 4 }}
          </span>
          <span v-else class="rank-number">{{ index + 4 }}</span>
        </div>
        
        <div class="user-info">
          <el-avatar :size="36" :src="item.avatar">
            {{ item.name?.charAt(0) || '用' }}
          </el-avatar>
          <div class="user-detail">
            <span class="user-name">{{ item.name }}</span>
            <span class="user-badge" v-if="item.badge">{{ item.badge }}</span>
          </div>
        </div>
        
        <div class="amount-info">
          <span class="amount">{{ item.amount }}</span>
          <span class="unit">时间币</span>
        </div>
        
        <div class="trend-info">
          <template v-if="item.trend === 'up'">
            <el-icon color="#67c23c"><CaretTop /></el-icon>
            <span class="trend-number up">{{ item.trendValue || 1 }}</span>
          </template>
          <template v-else-if="item.trend === 'down'">
            <el-icon color="#f56c6c"><CaretBottom /></el-icon>
            <span class="trend-number down">{{ item.trendValue || 1 }}</span>
          </template>
          <template v-else>
            <span class="trend-number same">-</span>
          </template>
        </div>
      </div>
      
      <el-empty v-if="!loading && rankingList.length === 0" description="暂无排行数据" />
    </div>
    
    <div class="ranking-footer" v-if="showMore && totalCount > 0">
      <el-button type="primary" text @click="handleLoadMore" :loading="loadingMore">
        查看更多排行
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, nextTick } from 'vue'
import { 
  Trophy, Refresh, TrendCharts, 
  CaretTop, CaretBottom 
} from '@element-plus/icons-vue'

const props = defineProps({
  data: {
    type: Array,
    default: () => []
  },
  title: {
    type: String,
    default: '爱心排行榜'
  },
  showHeader: {
    type: Boolean,
    default: true
  },
  showRefresh: {
    type: Boolean,
    default: false
  },
  showMore: {
    type: Boolean,
    default: true
  },
  loading: {
    type: Boolean,
    default: false
  },
  highlightedId: {
    type: [Number, String],
    default: null
  },
  totalCount: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['refresh', 'load-more', 'item-click'])

const isRefreshing = ref(false)
const loadingMore = ref(false)
const animateTopThree = ref(false)
const animateList = ref(false)

const topThree = computed(() => {
  const data = props.data || []
  return [
    data[0] || { name: '暂无', amount: 0 },
    data[1] || { name: '暂无', amount: 0 },
    data[2] || { name: '暂无', amount: 0 }
  ]
})

const rankingList = computed(() => {
  const data = props.data || []
  return data.slice(3).map((item, index) => ({
    ...item,
    isHighlighted: props.highlightedId === item.id
  }))
})

const hasTopThree = computed(() => {
  return (props.data || []).length > 0
})

function getRankClass(rank) {
  if (rank === 1) return 'gold'
  if (rank === 2) return 'silver'
  if (rank === 3) return 'bronze'
  return ''
}

function handleItemClick(item) {
  emit('item-click', item)
}

async function handleRefresh() {
  isRefreshing.value = true
  animateTopThree.value = false
  animateList.value = false
  
  emit('refresh')
  
  await nextTick()
  await nextTick()
  
  animateTopThree.value = true
  animateList.value = true
  isRefreshing.value = false
}

function handleLoadMore() {
  loadingMore.value = true
  emit('load-more')
  setTimeout(() => {
    loadingMore.value = false
  }, 1000)
}

watch(() => props.data, () => {
  animateTopThree.value = false
  animateList.value = false
  
  nextTick(() => {
    animateTopThree.value = true
    animateList.value = true
  })
}, { immediate: true })

onMounted(() => {
  setTimeout(() => {
    animateTopThree.value = true
    animateList.value = true
  }, 200)
})
</script>

<style scoped>
.ranking-container {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
}

.ranking-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.title {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
}

.top-three {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  gap: 16px;
  margin-bottom: 32px;
  padding: 20px 0;
}

.top-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  cursor: pointer;
  opacity: 0;
  transform: translateY(30px);
}

.top-item.animate-in {
  animation: popUp 0.6s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards;
}

.top-item:nth-child(1).animate-in { animation-delay: 0.2s; }
.top-item:nth-child(2).animate-in { animation-delay: 0s; }
.top-item:nth-child(3).animate-in { animation-delay: 0.4s; }

@keyframes popUp {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.top-item.second { order: 1; }
.top-item.first { order: 2; }
.top-item.third { order: 3; }

.rank-badge {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  color: #fff;
  font-size: 16px;
  margin-bottom: 8px;
  z-index: 2;
}

.rank-badge.gold {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  box-shadow: 0 4px 12px rgba(251, 191, 36, 0.4);
}

.rank-badge.silver {
  background: linear-gradient(135deg, #9ca3af 0%, #6b7280 100%);
  box-shadow: 0 4px 12px rgba(107, 114, 128, 0.4);
}

.rank-badge.bronze {
  background: linear-gradient(135deg, #cd7f32 0%, #a0522d 100%);
  box-shadow: 0 4px 12px rgba(160, 82, 45, 0.4);
}

.avatar-wrapper {
  position: relative;
  margin-bottom: 12px;
}

.crown-wrapper {
  position: absolute;
  top: -25px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 3;
}

.crown-icon {
  font-size: 28px;
  animation: crownBounce 1s ease-in-out infinite;
}

@keyframes crownBounce {
  0%, 100% {
    transform: translateY(0) rotate(-5deg);
  }
  50% {
    transform: translateY(-5px) rotate(5deg);
  }
}

.star-decoration {
  position: absolute;
  top: -10px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 30px;
  z-index: 1;
}

.star {
  color: #fbbf24;
  font-size: 16px;
  animation: starTwinkle 1.5s ease-in-out infinite;
}

.star:nth-child(1) { animation-delay: 0s; }
.star:nth-child(2) { animation-delay: 0.3s; }
.star:nth-child(3) { animation-delay: 0.6s; }

@keyframes starTwinkle {
  0%, 100% { opacity: 0.3; transform: scale(0.8); }
  50% { opacity: 1; transform: scale(1.2); }
}

.info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  margin-bottom: 8px;
}

.name {
  font-weight: 600;
  color: #303133;
  font-size: 15px;
}

.amount {
  font-weight: 700;
  color: #f56c6c;
  font-size: 14px;
}

.platform {
  width: 80px;
  border-radius: 8px 8px 0 0;
  position: relative;
}

.gold-platform {
  height: 60px;
  background: linear-gradient(180deg, #fbbf24 0%, #f59e0b 100%);
  box-shadow: 0 -4px 20px rgba(251, 191, 36, 0.3);
}

.silver-platform {
  height: 45px;
  background: linear-gradient(180deg, #9ca3af 0%, #6b7280 100%);
}

.bronze-platform {
  height: 35px;
  background: linear-gradient(180deg, #cd7f32 0%, #a0522d 100%);
}

.ranking-list {
  border-top: 1px solid #f0f0f0;
  padding-top: 16px;
}

.ranking-item {
  display: flex;
  align-items: center;
  padding: 14px 12px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  opacity: 0;
  transform: translateX(-20px);
  margin-bottom: 4px;
}

.ranking-item.animate-in {
  animation: slideIn 0.5s ease forwards;
}

@keyframes slideIn {
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.ranking-item:hover {
  background: #f5f7fa;
}

.ranking-item.is-highlighted {
  background: linear-gradient(135deg, #fff5f5 0%, #fff7e6 100%);
  border: 2px solid #f56c6c;
}

.rank-num {
  width: 40px;
  text-align: center;
  flex-shrink: 0;
}

.rank-number {
  font-size: 16px;
  font-weight: 500;
  color: #909399;
}

.rank-badge-small {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  color: #fff;
  font-size: 14px;
}

.rank-badge-small.gold { background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%); }
.rank-badge-small.silver { background: linear-gradient(135deg, #9ca3af 0%, #6b7280 100%); }
.rank-badge-small.bronze { background: linear-gradient(135deg, #cd7f32 0%, #a0522d 100%); }

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.user-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
}

.user-badge {
  font-size: 11px;
  color: #f56c6c;
  background: rgba(245, 108, 108, 0.1);
  padding: 2px 8px;
  border-radius: 10px;
}

.amount-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
  margin-right: 16px;
}

.amount-info .amount {
  font-size: 16px;
  font-weight: 700;
  color: #f56c6c;
}

.amount-info .unit {
  font-size: 11px;
  color: #909399;
}

.trend-info {
  width: 50px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 4px;
}

.trend-number {
  font-size: 13px;
  font-weight: 500;
}

.trend-number.up { color: #67c23c; }
.trend-number.down { color: #f56c6c; }
.trend-number.same { color: #909399; }

.ranking-footer {
  text-align: center;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

@media (max-width: 768px) {
  .ranking-container {
    padding: 16px;
    border-radius: 12px;
  }
  
  .top-three {
    gap: 8px;
    margin-bottom: 24px;
  }
  
  .top-item.first .avatar-wrapper .el-avatar {
    width: 55px !important;
    height: 55px !important;
  }
  
  .top-item.second .avatar-wrapper .el-avatar,
  .top-item.third .avatar-wrapper .el-avatar {
    width: 40px !important;
    height: 40px !important;
  }
  
  .gold-platform { height: 45px; }
  .silver-platform { height: 35px; }
  .bronze-platform { height: 28px; }
  
  .platform { width: 60px; }
  
  .name { font-size: 13px; }
  .amount { font-size: 12px; }
  
  .ranking-item {
    padding: 12px 8px;
  }
  
  .user-name { font-size: 13px; }
  .amount-info .amount { font-size: 14px; }
}
</style>
