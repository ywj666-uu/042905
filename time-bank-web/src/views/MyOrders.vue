<template>
  <div class="my-orders-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>我的订单</h2>
          <el-radio-group v-model="orderType" @change="fetchOrders">
            <el-radio-button value="consumer">我购买的</el-radio-button>
            <el-radio-button value="provider">我出售的</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" @tab-change="fetchOrders">
        <el-tab-pane label="全部" name="">
          <template #label>
            <span>全部</span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="待确认" name="pending">
          <template #label>
            <span>待确认</span>
            <el-badge :value="getStatusCount('pending')" class="item" />
          </template>
        </el-tab-pane>
        <el-tab-pane label="进行中" name="accepted">
          <template #label>
            <span>进行中</span>
            <el-badge :value="getStatusCount('accepted')" class="item" />
          </template>
        </el-tab-pane>
        <el-tab-pane label="已完成" name="completed">
          <template #label>
            <span>已完成</span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="已取消" name="cancelled">
          <template #label>
            <span>已取消</span>
          </template>
        </el-tab-pane>
      </el-tabs>
      
      <el-empty v-if="orders.length === 0" description="暂无订单" />
      
      <div v-else class="orders-list">
        <el-card v-for="order in orders" :key="order.id" class="order-card">
          <div class="order-header">
            <span class="order-id">订单号：{{ order.id }}</span>
            <el-tag :type="getStatusType(order.status)">
              {{ getStatusText(order.status) }}
            </el-tag>
          </div>
          
          <div class="order-content">
            <div class="order-info">
              <h4>{{ order.serviceTitle }}</h4>
              <p>
                <span>服务者：{{ order.providerName }}</span>
                <span style="margin-left: 20px">购买者：{{ order.consumerName }}</span>
              </p>
              <p v-if="order.serviceDate">
                服务时间：{{ order.serviceDate }}
              </p>
              <p v-if="order.remark">
                备注：{{ order.remark }}
              </p>
            </div>
            <div class="order-price">
              <span class="price-label">金额</span>
              <span class="price-value">{{ order.timeAmount }} 小时</span>
            </div>
          </div>
          
          <div class="order-actions">
            <el-button
              v-if="orderType === 'provider' && order.status === 'pending'"
              type="primary"
              size="small"
              @click="handleAccept(order.id)"
            >
              接受订单
            </el-button>
            
            <el-button
              v-if="order.status === 'accepted'"
              type="success"
              size="small"
              @click="handleComplete(order.id)"
            >
              确认完成
            </el-button>
            
            <el-button
              v-if="order.status === 'pending' || order.status === 'accepted'"
              type="danger"
              size="small"
              plain
              @click="handleCancel(order.id)"
            >
              取消订单
            </el-button>
            
            <el-button
              v-if="order.status === 'completed' && orderType === 'consumer' && !order.providerRating"
              type="primary"
              size="small"
              plain
              @click="showRatingDialog(order, 'provider')"
            >
              评价服务者
            </el-button>
            
            <el-button
              v-if="order.status === 'completed' && orderType === 'provider' && !order.consumerRating"
              type="primary"
              size="small"
              plain
              @click="showRatingDialog(order, 'consumer')"
            >
              评价购买者
            </el-button>
          </div>
        </el-card>
      </div>
    </el-card>
    
    <el-dialog
      v-model="ratingDialogVisible"
      title="评价"
      width="400px"
    >
      <el-form label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="ratingForm.rating" :max="5" />
        </el-form-item>
        <el-form-item label="评价">
          <el-input
            v-model="ratingForm.comment"
            type="textarea"
            :rows="3"
            placeholder="请输入评价内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ratingDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="ratingLoading" @click="submitRating">
          提交评价
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { orderApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const orderType = ref('consumer')
const activeTab = ref('')
const orders = ref([])

const ratingDialogVisible = ref(false)
const ratingLoading = ref(false)
const currentOrder = ref(null)
const ratingType = ref('')

const ratingForm = ref({
  rating: 5,
  comment: ''
})

onMounted(() => {
  fetchOrders()
})

async function fetchOrders() {
  try {
    let res
    if (orderType.value === 'consumer') {
      res = await orderApi.getMyConsumerOrders(activeTab.value)
    } else {
      res = await orderApi.getMyProviderOrders(activeTab.value)
    }
    
    if (res.data.success) {
      orders.value = res.data.data
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
  }
}

function getStatusCount(status) {
  return orders.value.filter(o => o.status === status).length
}

function getStatusType(status) {
  const typeMap = {
    'pending': 'warning',
    'accepted': 'primary',
    'completed': 'success',
    'cancelled': 'info'
  }
  return typeMap[status] || 'info'
}

function getStatusText(status) {
  const textMap = {
    'pending': '待确认',
    'accepted': '进行中',
    'completed': '已完成',
    'cancelled': '已取消'
  }
  return textMap[status] || status
}

async function handleAccept(orderId) {
  try {
    await ElMessageBox.confirm('确定接受该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await orderApi.accept(orderId)
    if (res.data.success) {
      ElMessage.success('已接受订单')
      fetchOrders()
    }
  } catch {}
}

async function handleComplete(orderId) {
  try {
    await ElMessageBox.confirm('确认订单已完成？确认后时间币将自动转账。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await orderApi.complete(orderId)
    if (res.data.success) {
      ElMessage.success('订单已完成，时间币已转账')
      fetchOrders()
    }
  } catch {}
}

async function handleCancel(orderId) {
  try {
    await ElMessageBox.confirm('确定取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await orderApi.cancel(orderId)
    if (res.data.success) {
      ElMessage.success('订单已取消')
      fetchOrders()
    }
  } catch {}
}

function showRatingDialog(order, type) {
  currentOrder.value = order
  ratingType.value = type
  ratingForm.value = { rating: 5, comment: '' }
  ratingDialogVisible.value = true
}

async function submitRating() {
  if (!ratingForm.value.rating) {
    ElMessage.warning('请选择评分')
    return
  }
  
  ratingLoading.value = true
  try {
    let res
    if (ratingType.value === 'provider') {
      res = await orderApi.rateProvider(currentOrder.value.id, {
        rating: ratingForm.value.rating,
        comment: ratingForm.value.comment
      })
    } else {
      res = await orderApi.rateConsumer(currentOrder.value.id, {
        rating: ratingForm.value.rating,
        comment: ratingForm.value.comment
      })
    }
    
    if (res.data.success) {
      ElMessage.success('评价成功')
      ratingDialogVisible.value = false
      fetchOrders()
    }
  } catch (error) {
    console.error('评价失败:', error)
  } finally {
    ratingLoading.value = false
  }
}
</script>

<style scoped>
.my-orders-page {
  padding: 20px;
  max-width: 1000px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.order-card {
  border-radius: 8px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.order-id {
  color: #909399;
  font-size: 13px;
}

.order-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.order-info h4 {
  margin: 0 0 10px;
  font-size: 16px;
}

.order-info p {
  margin: 5px 0;
  color: #606266;
  font-size: 14px;
}

.order-price {
  text-align: right;
}

.order-price .price-label {
  display: block;
  color: #909399;
  font-size: 13px;
}

.order-price .price-value {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
}

.order-actions {
  margin-top: 15px;
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.item {
  margin-left: 10px;
}
</style>
