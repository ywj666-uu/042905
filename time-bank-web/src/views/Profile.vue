<template>
  <div class="profile-page">
    <el-card class="profile-card">
      <template #header>
        <h2>个人中心</h2>
      </template>
      
      <el-row :gutter="40">
        <el-col :span="8">
          <div class="user-info-section">
            <div class="avatar-section">
              <el-avatar :size="100">
                {{ userStore.userInfo?.nickname?.charAt(0) || userStore.userInfo?.username?.charAt(0) }}
              </el-avatar>
              <h3>{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</h3>
              <p class="username">@{{ userStore.userInfo?.username }}</p>
            </div>
            
            <el-divider />
            
            <div class="stats-section">
              <div class="stat-item">
                <span class="stat-value time-coin">{{ userStore.userInfo?.timeBalance || 0 }}</span>
                <span class="stat-label">时间余额</span>
              </div>
              <div class="stat-item">
                <span class="stat-value credit-score">{{ userStore.userInfo?.creditScore || 100 }}</span>
                <span class="stat-label">信用分</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ userStore.userInfo?.totalServices || 0 }}</span>
                <span class="stat-label">服务次数</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ userStore.userInfo?.totalOrders || 0 }}</span>
                <span class="stat-label">订单次数</span>
              </div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="16">
          <div class="edit-section">
            <h3>编辑资料</h3>
            <el-form
              ref="formRef"
              :model="profileForm"
              :rules="rules"
              label-width="100px"
            >
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
              </el-form-item>
              
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              
              <el-form-item label="修改密码">
                <el-input
                  v-model="profileForm.password"
                  type="password"
                  placeholder="不修改请留空"
                  show-password
                />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" :loading="loading" @click="handleUpdate">
                  保存修改
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)

const profileForm = reactive({
  nickname: '',
  email: '',
  phone: '',
  password: ''
})

const rules = {
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

onMounted(() => {
  if (userStore.userInfo) {
    profileForm.nickname = userStore.userInfo.nickname || ''
    profileForm.email = userStore.userInfo.email || ''
    profileForm.phone = userStore.userInfo.phone || ''
  }
})

async function handleUpdate() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  const updateData = {}
  if (profileForm.nickname) updateData.nickname = profileForm.nickname
  if (profileForm.email) updateData.email = profileForm.email
  if (profileForm.phone) updateData.phone = profileForm.phone
  if (profileForm.password) updateData.password = profileForm.password
  
  if (Object.keys(updateData).length === 0) {
    ElMessage.info('没有需要修改的内容')
    return
  }
  
  loading.value = true
  const success = await userStore.updateProfile(updateData)
  loading.value = false
}
</script>

<style scoped>
.profile-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.profile-card :deep(.el-card__header) h2 {
  margin: 0;
  font-size: 20px;
}

.user-info-section {
  text-align: center;
}

.avatar-section {
  margin-bottom: 20px;
}

.avatar-section h3 {
  margin: 15px 0 5px;
  font-size: 20px;
}

.avatar-section .username {
  color: #909399;
  font-size: 14px;
}

.stats-section {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.stats-section .stat-item {
  flex: 1;
  min-width: 80px;
  text-align: center;
  padding: 15px 5px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stats-section .stat-value {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stats-section .stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 5px;
}

.time-coin {
  color: #f56c6c !important;
}

.credit-score {
  color: #e6a23c !important;
}

.edit-section h3 {
  font-size: 18px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}
</style>
