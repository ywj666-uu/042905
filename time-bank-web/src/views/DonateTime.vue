<template>
  <div class="donate-time-page">
    <DonationSuccess
      v-model:visible="showSuccessModal"
      :donation-info="successDonationInfo"
      :ranking-info="rankingInfo"
      @close="handleSuccessClose"
    />
    
    <div class="page-header">
      <h1>捐赠时间币</h1>
      <p>将您过剩的时间币捐赠给需要帮助的人</p>
    </div>
    
    <div class="donate-container">
      <div class="user-balance">
        <el-card>
          <template #header>
            <div class="balance-header">
              <el-icon color="#409eff"><Coin /></el-icon>
              <span>我的时间币余额</span>
            </div>
          </template>
          <div class="balance-amount">
            <span class="amount">{{ userStore.userInfo?.timeBalance || 0 }}</span>
            <span class="unit">时间币</span>
          </div>
          <div class="balance-tip" v-if="userStore.userInfo?.timeBalance === 0">
            <el-icon><Warning /></el-icon>
            您的时间币余额为0，无法进行捐赠
          </div>
        </el-card>
      </div>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="donate-form"
      >
        <el-form-item label="选择受助对象" prop="beneficiaryId">
          <el-select 
            v-model="form.beneficiaryId" 
            placeholder="请选择要捐赠的对象"
            style="width: 100%"
            filterable
            @change="handleBeneficiaryChange"
          >
            <el-option-group
              v-for="group in beneficiaryGroups"
              :key="group.label"
              :label="group.label"
            >
              <el-option
                v-for="item in group.options"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-option-group>
            <el-option label="其他（自定义名称）" :value="0" />
          </el-select>
          
          <div v-if="form.beneficiaryId === 0" class="custom-name-input">
            <el-input
              v-model="form.beneficiaryName"
              placeholder="请输入受助对象名称"
              style="margin-top: 10px;"
            />
            <el-select
              v-model="form.beneficiaryType"
              placeholder="请选择类型"
              style="width: 100%; margin-top: 10px;"
            >
              <el-option label="孤寡老人" value="elderly" />
              <el-option label="困境儿童" value="children" />
              <el-option label="残障人士" value="disabled" />
              <el-option label="单亲家庭" value="single_parent" />
              <el-option label="低收入家庭" value="low_income" />
              <el-option label="其他" value="other" />
            </el-select>
          </div>
        </el-form-item>
        
        <el-form-item label="捐赠金额" prop="timeAmount">
          <el-input-number
            v-model="form.timeAmount"
            :min="1"
            :max="Math.min(100, userStore.userInfo?.timeBalance || 0)"
            :step="1"
            size="large"
            style="width: 200px"
          />
          <span class="form-unit">时间币</span>
          
          <div class="quick-amounts">
            <el-button 
              v-for="amount in quickAmounts" 
              :key="amount"
              size="small"
              :type="form.timeAmount === amount ? 'primary' : 'default'"
              @click="form.timeAmount = Math.min(amount, userStore.userInfo?.timeBalance || 0)"
              :disabled="amount > (userStore.userInfo?.timeBalance || 0)"
            >
              {{ amount }}
            </el-button>
          </div>
        </el-form-item>
        
        <el-form-item label="留言寄语（可选）">
          <el-input
            v-model="form.donorMessage"
            type="textarea"
            :rows="3"
            placeholder="写下您想说的话..."
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item>
          <el-checkbox v-model="form.anonymous">
            匿名捐赠（不显示您的姓名）
          </el-checkbox>
        </el-form-item>
        
        <el-form-item>
          <div class="donate-preview" v-if="form.timeAmount > 0">
            <div class="preview-label">捐赠预览</div>
            <div class="preview-content">
              <p>您将向 <strong>{{ selectedBeneficiary?.name || form.beneficiaryName || '受助对象' }}</strong> 捐赠</p>
              <p class="preview-amount">{{ form.timeAmount }} <span>时间币</span></p>
              <p class="preview-message" v-if="form.donorMessage">"{{ form.donorMessage }}"</p>
            </div>
          </div>
        </el-form-item>
        
        <el-form-item>
          <div class="form-actions">
            <el-button size="large" @click="goBack">取消</el-button>
            <el-button 
              type="primary" 
              size="large" 
              :loading="loading"
              :disabled="!canDonate"
              @click="handleSubmit"
            >
              <el-icon><Heart /></el-icon>
              确认捐赠
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="impact-section">
      <el-card>
        <template #header>
          <div class="impact-header">
            <el-icon color="#f56c6c"><Heart /></el-icon>
            <span>您的爱心将产生的影响</span>
          </div>
        </template>
        <div class="impact-cards">
          <div class="impact-card">
            <div class="impact-icon">
              <el-icon :size="32"><ShoppingCart /></el-icon>
            </div>
            <h4>代取快递</h4>
            <p>约 {{ Math.floor(form.timeAmount / 2) }} 次代取快递服务</p>
          </div>
          <div class="impact-card">
            <div class="impact-icon">
              <el-icon :size="32"><UserFilled /></el-icon>
            </div>
            <h4>陪伴服务</h4>
            <p>约 {{ form.timeAmount }} 小时的陪伴服务</p>
          </div>
          <div class="impact-card">
            <div class="impact-icon">
              <el-icon :size="32"><Reading /></el-icon>
            </div>
            <h4>技能教学</h4>
            <p>约 {{ Math.floor(form.timeAmount / 1.5) }} 小时的技能教学</p>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { donationApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Coin, Warning, Heart, ShoppingCart, 
  UserFilled, Reading
} from '@element-plus/icons-vue'

import DonationSuccess from '@/components/DonationSuccess.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const beneficiaries = ref([])
const selectedBeneficiary = ref(null)

const showSuccessModal = ref(false)
const successDonationInfo = ref({
  amount: 0,
  beneficiary: '',
  message: '',
  totalDonated: 0
})
const rankingInfo = ref(null)

const quickAmounts = [1, 5, 10, 20, 50]

const form = reactive({
  beneficiaryId: null,
  beneficiaryName: '',
  beneficiaryType: 'other',
  timeAmount: 1,
  donorMessage: '',
  anonymous: false
})

const rules = {
  beneficiaryId: [
    { required: true, message: '请选择受助对象', trigger: 'change' }
  ],
  timeAmount: [
    { required: true, message: '请输入捐赠金额', trigger: 'blur' },
    { min: 1, message: '捐赠金额至少为1时间币', trigger: 'blur' }
  ]
}

const canDonate = computed(() => {
  return (userStore.userInfo?.timeBalance || 0) >= form.timeAmount && form.timeAmount > 0
})

const beneficiaryGroups = computed(() => {
  const groups = {}
  beneficiaries.value.forEach(b => {
    const type = b.type || 'other'
    if (!groups[type]) {
      groups[type] = []
    }
    groups[type].push({
      value: b.id,
      label: b.name,
      ...b
    })
  })
  
  const typeLabels = {
    elderly: '孤寡老人',
    children: '困境儿童',
    disabled: '残障人士',
    single_parent: '单亲家庭',
    low_income: '低收入家庭',
    other: '其他'
  }
  
  return Object.entries(groups).map(([key, options]) => ({
    label: typeLabels[key] || key,
    options
  }))
})

function goBack() {
  router.push('/donations')
}

function handleBeneficiaryChange(id) {
  if (id && id > 0) {
    selectedBeneficiary.value = beneficiaries.value.find(b => b.id === id) || null
    if (selectedBeneficiary.value) {
      form.beneficiaryName = selectedBeneficiary.value.name
      form.beneficiaryType = selectedBeneficiary.value.type
    }
  } else {
    selectedBeneficiary.value = null
    form.beneficiaryName = ''
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const beneficiaryName = selectedBeneficiary.value?.name || form.beneficiaryName
        
        await ElMessageBox.confirm(
          `确认向 ${beneficiaryName} 捐赠 ${form.timeAmount} 时间币吗？\n\n捐赠后将无法撤销。`,
          '确认捐赠',
          {
            confirmButtonText: '确认捐赠',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        loading.value = true
        
        const submitData = {
          timeAmount: form.timeAmount,
          beneficiaryId: form.beneficiaryId || undefined,
          beneficiaryType: form.beneficiaryType,
          beneficiaryName: beneficiaryName,
          donorMessage: form.donorMessage || undefined,
          anonymous: form.anonymous
        }
        
        const res = await donationApi.createTimeDonation(submitData)
        
        if (res.data.success) {
          ElMessage.success({
            message: '捐赠成功！感谢您的爱心！',
            duration: 3000
          })
          
          if (userStore.userInfo) {
            userStore.userInfo.timeBalance -= form.timeAmount
          }
          
          showSuccessDonation(
            form.timeAmount,
            beneficiaryName,
            form.donorMessage,
            (userStore.userInfo?.timeBalance || 0) + form.timeAmount
          )
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('捐赠失败:', error)
          ElMessage.error(error.response?.data?.message || '捐赠失败，请稍后重试')
        }
      } finally {
        loading.value = false
      }
    }
  })
}

async function fetchBeneficiaries() {
  try {
    const res = await donationApi.getBeneficiaries()
    if (res.data.success) {
      beneficiaries.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取受助对象失败:', error)
  }
}

function showSuccessDonation(amount, beneficiary, message = '', totalDonated = 0) {
  successDonationInfo.value = {
    amount,
    beneficiary,
    message,
    totalDonated
  }
  
  rankingInfo.value = {
    currentRank: 3,
    userName: userStore.userInfo?.nickname || userStore.userInfo?.username || '我',
    totalAmount: totalDonated || amount,
    rankUp: 2
  }
  
  showSuccessModal.value = true
}

function handleSuccessClose() {
  showSuccessModal.value = false
  router.push('/donations')
}

onMounted(() => {
  fetchBeneficiaries()
  
  if (route.query.beneficiaryId) {
    form.beneficiaryId = parseInt(route.query.beneficiaryId) || null
  }
  if (route.query.beneficiaryName) {
    form.beneficiaryName = route.query.beneficiaryName
  }
})
</script>

<style scoped>
.donate-time-page {
  max-width: 700px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 28px;
  margin: 0 0 10px 0;
  color: #303133;
}

.page-header p {
  color: #909399;
  margin: 0;
}

.donate-container {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.user-balance {
  margin-bottom: 30px;
}

.balance-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.balance-amount {
  text-align: center;
  padding: 20px;
}

.balance-amount .amount {
  font-size: 42px;
  font-weight: bold;
  color: #409eff;
}

.balance-amount .unit {
  font-size: 16px;
  color: #909399;
  margin-left: 8px;
}

.balance-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: center;
  padding: 10px;
  background: #fdf6ec;
  border-radius: 8px;
  color: #e6a23c;
  font-size: 14px;
}

.donate-form {
  max-width: 100%;
}

.custom-name-input {
  margin-top: 10px;
}

.form-unit {
  margin-left: 15px;
  color: #606266;
}

.quick-amounts {
  margin-top: 15px;
  display: flex;
  gap: 10px;
}

.donate-preview {
  background: linear-gradient(135deg, #fff5f5 0%, #fff7e6 100%);
  border-radius: 12px;
  padding: 20px;
  border: 2px dashed #f56c6c;
}

.preview-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.preview-content {
  text-align: center;
}

.preview-content p {
  margin: 10px 0;
  font-size: 16px;
  color: #606266;
}

.preview-amount {
  font-size: 36px;
  font-weight: bold;
  color: #f56c6c;
  margin: 15px 0;
}

.preview-amount span {
  font-size: 18px;
  font-weight: normal;
  color: #909399;
}

.preview-message {
  font-style: italic;
  color: #909399;
  padding: 0 20px;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}

.impact-section {
  margin-top: 30px;
}

.impact-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.impact-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-top: 10px;
}

.impact-card {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.impact-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 15px;
  color: #fff;
}

.impact-card h4 {
  font-size: 16px;
  margin: 0 0 10px 0;
  color: #303133;
}

.impact-card p {
  font-size: 13px;
  color: #909399;
  margin: 0;
}
</style>
