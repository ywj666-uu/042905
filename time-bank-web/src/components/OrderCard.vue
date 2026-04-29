<template>
  <el-card class="order-card" shadow="hover">
    <order-header
      :order-type="orderType"
      :title="headerTitle"
      :order-id="order.id"
      :status="order.status"
    />
    
    <div class="order-content">
      <div class="order-left">
        <h4 class="service-title">{{ order.serviceTitle }}</h4>
        
        <div class="info-section">
          <order-info-row
            icon="user"
            :label="counterpartyLabel"
            :value="counterpartyName"
          />
          
          <order-info-row
            v-if="order.serviceDate"
            icon="calendar"
            label="服务时间"
            :value="formatDate(order.serviceDate)"
          />
          
          <order-info-row
            v-if="order.serviceLocation"
            icon="location"
            label="服务地点"
            :value="order.serviceLocation"
          />
          
          <order-info-row
            v-if="order.contactPhone"
            icon="phone"
            label="联系电话"
            :value="order.contactPhone"
          />
          
          <order-info-row
            v-if="order.remark"
            icon="message"
            label="备注"
            :value="order.remark"
          />
        </div>
        
        <service-progress
          v-if="isConsumer && showProgress"
          :percentage="progressPercentage"
          :status-type="progressStatus"
          :status="order.status"
          class="progress-section"
        />
        
        <order-rating
          v-if="hasRating"
          :rating="ratingValue"
          :comment="ratingComment"
          :label="ratingLabel"
          class="rating-section"
        />
      </div>
      
      <div class="order-right">
        <order-amount
          :amount="order.timeAmount"
          :label="amountLabel"
          :is-income="isProvider"
          :hint="amountHint"
          :hint-type="isProvider ? 'success' : 'warning'"
        />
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
import { toRefs } from 'vue'
import { useOrderLogic } from '@/composables/useOrderLogic'
import OrderHeader from './OrderHeader.vue'
import OrderInfoRow from './OrderInfoRow.vue'
import OrderAmount from './OrderAmount.vue'
import ServiceProgress from './ServiceProgress.vue'
import OrderRating from './OrderRating.vue'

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

const orderRef = toRefs(props).order
const orderTypeRef = toRefs(props).orderType

const {
  isConsumer,
  isProvider,
  headerTitle,
  counterpartyName,
  counterpartyLabel,
  amountLabel,
  amountHint,
  progressPercentage,
  progressStatus,
  showProgress,
  hasRating,
  ratingValue,
  ratingComment,
  ratingLabel,
  formatDate
} = useOrderLogic(orderRef, orderTypeRef)
</script>

<style scoped>
.order-card {
  border-radius: 12px;
  transition: all 0.3s;
}

.order-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.order-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 24px;
  margin-top: 16px;
}

.order-left {
  flex: 1;
  min-width: 0;
}

.order-right {
  flex-shrink: 0;
}

.service-title {
  margin: 0 0 16px;
  font-size: 17px;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.info-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.progress-section {
  margin-top: 16px;
}

.rating-section {
  margin-top: 16px;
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
