<template>
  <div class="my-orders-page">
    <el-card v-loading="loading" element-loading-text="加载中..." element-loading-svg="circular">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon :size="24" color="#409eff"><Document /></el-icon>
            <h2>我的订单</h2>
          </div>
          <el-radio-group v-model="orderType" size="large">
            <el-radio-button :value="ORDER_TYPES.CONSUMER">
              <el-icon><ShoppingCart /></el-icon>
              <span>我购买的</span>
            </el-radio-button>
            <el-radio-button :value="ORDER_TYPES.PROVIDER">
              <el-icon><Sell /></el-icon>
              <span>我出售的</span>
            </el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" class="order-tabs" @tab-change="onTabChange">
        <el-tab-pane
          v-for="tab in tabs"
          :key="tab.name"
          :label="tab.label"
          :name="tab.name"
        >
          <template #label>
            <span>{{ tab.label }}</span>
            <el-badge 
              v-if="tab.showBadge" 
              :value="tab.count?.value" 
              :hidden="tab.count?.value === 0"
              class="tab-badge"
            />
          </template>
        </el-tab-pane>
      </el-tabs>
      
      <div class="orders-content">
        <template v-if="loading">
          <div class="skeleton-list">
            <order-card-skeleton v-for="i in 3" :key="i" />
          </div>
        </template>
        
        <template v-else-if="orders.length === 0">
          <el-empty 
            :description="emptyDescription"
            :image-size="120"
          >
            <el-button type="primary" @click="$router.push('/services')">
              去逛逛服务广场
            </el-button>
          </el-empty>
        </template>
        
        <template v-else>
          <div class="orders-list">
            <order-card
              v-for="order in orders"
              :key="order.id"
              :order="order"
              :order-type="orderType"
              :actions="getAvailableActions(order, orderType)"
              @action="handleAction"
            />
          </div>
        </template>
      </div>
    </el-card>
    
    <el-dialog
      v-model="ratingDialogVisible"
      :title="ratingTitle"
      width="450px"
      :close-on-click-modal="false"
    >
      <el-form label-width="80px" class="rating-form">
        <el-form-item label="评分">
          <div class="rating-section">
            <el-rate 
              v-model="ratingForm.rating" 
              :max="5" 
              :texts="['极差', '失望', '一般', '满意', '惊喜']"
              show-text
              :colors="['#f56c6c', '#e6a23c', '#e6a23c', '#67c23a', '#67c23a']"
            />
          </div>
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="ratingForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入您的评价内容，帮助其他用户了解这次服务..."
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="closeRatingDialog">取消</el-button>
        <el-button type="primary" :loading="ratingLoading" @click="submitRating">
          提交评价
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { Document, ShoppingCart, Sell } from '@element-plus/icons-vue'
import OrderCard from '@/components/OrderCard.vue'
import OrderCardSkeleton from '@/components/OrderCardSkeleton.vue'
import { useOrders } from '@/composables/useOrders'
import { useRating, useOrderActions } from '@/composables/useRating'

const {
  orderType,
  activeTab,
  orders,
  loading,
  tabs,
  fetchOrders,
  getAvailableActions,
  ORDER_TYPES,
  ORDER_STATUSES
} = useOrders()

const {
  ratingDialogVisible,
  ratingLoading,
  ratingForm,
  ratingTitle,
  openRatingDialog,
  closeRatingDialog,
  submitRating,
  RATING_TYPES
} = useRating(onRatingSuccess)

const {
  handleAccept,
  handleComplete,
  handleCancel
} = useOrderActions(onActionSuccess)

const emptyDescription = computed(() => {
  if (orderType.value === ORDER_TYPES.CONSUMER) {
    if (activeTab.value === ORDER_STATUSES.COMPLETED) {
      return '您还没有已完成的订单'
    }
    if (activeTab.value === ORDER_STATUSES.PENDING) {
      return '您还没有待确认的订单'
    }
    return '您还没有购买过任何服务'
  } else {
    if (activeTab.value === ORDER_STATUSES.COMPLETED) {
      return '您还没有已完成的服务订单'
    }
    if (activeTab.value === ORDER_STATUSES.PENDING) {
      return '您还没有待确认的服务订单'
    }
    return '您还没有提供过任何服务'
  }
})

onMounted(() => {
  fetchOrders()
})

function onTabChange() {
  fetchOrders()
}

function onRatingSuccess() {
  fetchOrders()
}

function onActionSuccess() {
  fetchOrders()
}

async function handleAction({ key, order }) {
  switch (key) {
    case 'accept':
      await handleAccept(order.id)
      break
    case 'complete':
      await handleComplete(order.id)
      break
    case 'cancel':
      await handleCancel(order.id)
      break
    case 'rate_provider':
      openRatingDialog(order, RATING_TYPES.PROVIDER)
      break
    case 'rate_consumer':
      openRatingDialog(order, RATING_TYPES.CONSUMER)
      break
  }
}
</script>

<style scoped>
.my-orders-page {
  padding: 20px;
  max-width: 1100px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-left h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.el-radio-group {
  background: #f5f7fa;
  padding: 4px;
  border-radius: 8px;
}

.el-radio-button--large {
  border-radius: 6px;
}

.el-radio-button__inner {
  display: flex;
  align-items: center;
  gap: 6px;
  border: none;
  font-weight: 500;
}

.order-tabs {
  margin-bottom: 20px;
}

.order-tabs :deep(.el-tabs__nav-wrap) {
  margin-bottom: 0;
}

.order-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 500;
}

.tab-badge {
  margin-left: 6px;
}

.tab-badge :deep(.el-badge__content) {
  top: -8px;
  right: -12px;
}

.orders-content {
  min-height: 200px;
}

.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.rating-form {
  margin-top: 20px;
}

.rating-section {
  display: flex;
  align-items: center;
}

.rating-section :deep(.el-rate) {
  margin-right: 10px;
}

.rating-section :deep(.el-rate__text) {
  color: #606266;
  font-size: 13px;
}
</style>
