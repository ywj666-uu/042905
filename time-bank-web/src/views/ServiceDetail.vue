<template>
  <div class="service-detail-page">
    <el-button
      type="text"
      icon="ArrowLeft"
      @click="$router.back()"
      class="back-btn"
    >
      返回
    </el-button>
    
    <el-row :gutter="30">
      <el-col :span="16">
        <el-card class="service-card">
          <template #header>
            <div class="card-header">
              <h2>{{ service.title }}</h2>
              <el-tag :type="getCategoryTagType(service.category)" size="large">
                {{ service.category }}
              </el-tag>
            </div>
          </template>
          
          <div class="service-content">
            <div class="price-section">
              <span class="price-label">价格：</span>
              <span class="price-value">{{ service.timePrice }}</span>
              <span class="price-unit">小时</span>
            </div>
            
            <div class="info-section">
              <div class="info-item">
                <el-icon><Location /></el-icon>
                <span>{{ service.location || '不限地区' }}</span>
              </div>
              <div class="info-item">
                <el-icon><View /></el-icon>
                <span>{{ service.viewCount || 0 }} 次浏览</span>
              </div>
              <div class="info-item" v-if="service.contactInfo">
                <el-icon><Phone /></el-icon>
                <span>{{ service.contactInfo }}</span>
              </div>
            </div>
            
            <div class="description-section">
              <h4>服务描述</h4>
              <p>{{ service.description || '暂无描述' }}</p>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="provider-card">
          <template #header>
            <h3>服务提供者</h3>
          </template>
          
          <div class="provider-info">
            <el-avatar :size="60">
              {{ providerName?.charAt(0) }}
            </el-avatar>
            <div class="provider-text">
              <h4>{{ providerName }}</h4>
            </div>
          </div>
          
          <el-divider />
          
          <div class="action-section">
            <el-button
              type="primary"
              size="large"
              class="order-btn"
              :disabled="!userStore.isLoggedIn"
              @click="showOrderDialog"
            >
              立即预约
            </el-button>
            <el-button
              v-if="!userStore.isLoggedIn"
              type="primary"
              size="large"
              class="login-btn"
              @click="$router.push('/login')"
            >
              登录后预约
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog
      v-model="orderDialogVisible"
      title="预约服务"
      width="500px"
    >
      <el-form :model="orderForm" label-width="100px">
        <el-form-item label="服务价格">
          <span class="price-value">{{ service.timePrice }} 小时</span>
        </el-form-item>
        <el-form-item label="服务时间">
          <el-date-picker
            v-model="orderForm.serviceDate"
            type="datetime"
            placeholder="选择服务时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="服务地点">
          <el-input
            v-model="orderForm.serviceLocation"
            placeholder="请输入服务地点"
          />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input
            v-model="orderForm.contactPhone"
            placeholder="请输入联系电话"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="orderForm.remark"
            type="textarea"
            :rows="3"
            placeholder="有什么特殊要求吗？"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="orderDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="orderLoading" @click="handleOrder">
          确认预约
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { serviceApi, orderApi } from '@/api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()

const service = ref({})
const orderDialogVisible = ref(false)
const orderLoading = ref(false)

const orderForm = reactive({
  serviceDate: null,
  serviceLocation: '',
  contactPhone: '',
  remark: ''
})

const providerName = computed(() => {
  return service.value.providerName || '未知用户'
})

onMounted(async () => {
  await fetchServiceDetail()
})

async function fetchServiceDetail() {
  try {
    const res = await serviceApi.getById(route.params.id)
    if (res.data.success) {
      service.value = res.data.data
    }
  } catch (error) {
    console.error('获取服务详情失败:', error)
  }
}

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

function showOrderDialog() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  orderDialogVisible.value = true
}

async function handleOrder() {
  if (!orderForm.serviceDate) {
    ElMessage.warning('请选择服务时间')
    return
  }
  
  orderLoading.value = true
  try {
    const res = await orderApi.create({
      serviceId: service.value.id,
      serviceDate: orderForm.serviceDate,
      serviceLocation: orderForm.serviceLocation,
      contactPhone: orderForm.contactPhone,
      remark: orderForm.remark
    })
    
    if (res.data.success) {
      ElMessage.success('预约成功！等待服务者确认')
      orderDialogVisible.value = false
    }
  } catch (error) {
    console.error('预约失败:', error)
  } finally {
    orderLoading.value = false
  }
}
</script>

<style scoped>
.service-detail-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.back-btn {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 24px;
}

.price-section {
  display: flex;
  align-items: baseline;
  margin-bottom: 20px;
}

.price-label {
  font-size: 16px;
  color: #606266;
}

.price-value {
  font-size: 32px;
  font-weight: bold;
  color: #f56c6c;
  margin: 0 5px;
}

.price-unit {
  font-size: 14px;
  color: #909399;
}

.info-section {
  display: flex;
  gap: 30px;
  margin-bottom: 25px;
  color: #606266;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.description-section h4 {
  font-size: 16px;
  margin-bottom: 10px;
  color: #303133;
}

.description-section p {
  color: #606266;
  line-height: 1.8;
  white-space: pre-wrap;
}

.provider-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.provider-text h4 {
  margin: 0;
  font-size: 16px;
}

.action-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.order-btn, .login-btn {
  width: 100%;
  background: linear-gradient(135deg, #409eff, #67c23a);
  border: none;
}
</style>
