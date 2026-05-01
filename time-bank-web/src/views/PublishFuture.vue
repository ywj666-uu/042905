<template>
  <div class="publish-future-page">
    <div class="page-header">
      <h1>发布时间期货</h1>
      <p>发布未来日期的服务需求，让他人提前抢单</p>
    </div>
    
    <div class="form-container">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="publish-form"
      >
        <el-row :gutter="20">
          <el-col :span="16">
            <el-form-item label="任务标题" prop="title">
              <el-input
                v-model="form.title"
                placeholder="请输入任务标题，例如：下周三帮忙代取快递"
                maxlength="50"
                show-word-limit
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="服务分类" prop="category">
              <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
                <el-option label="代取快递" value="快递" />
                <el-option label="家政服务" value="家政" />
                <el-option label="代购服务" value="代购" />
                <el-option label="陪伴服务" value="陪伴" />
                <el-option label="技能教学" value="教学" />
                <el-option label="其他服务" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="任务描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述您的需求，包括具体内容、地点、注意事项等..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-divider content-position="left">时间安排</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="目标服务日期" prop="targetDate">
              <el-date-picker
                v-model="form.targetDate"
                type="datetime"
                placeholder="请选择服务日期和时间"
                style="width: 100%"
                :disabled-date="disabledDate"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="过期时间" prop="expireDate">
              <el-date-picker
                v-model="form.expireDate"
                type="datetime"
                placeholder="请选择任务过期时间"
                style="width: 100%"
                :disabled-date="disabledDate"
              />
              <div class="form-tip">如不设置，将在服务日期前一天过期</div>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider content-position="left">报酬设置</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="基础报酬" prop="baseReward">
              <el-input-number
                v-model="form.baseReward"
                :min="0.5"
                :max="100"
                :step="0.5"
                placeholder="时间币"
                style="width: 100%"
              />
              <div class="form-tip">单位：时间币</div>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="追加悬赏" prop="extraReward">
              <el-input-number
                v-model="form.extraReward"
                :min="0"
                :max="100"
                :step="1"
                placeholder="可选"
                style="width: 100%"
              />
              <div class="form-tip">吸引更多人抢单</div>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="紧急程度" prop="urgencyLevel">
              <el-select v-model="form.urgencyLevel" placeholder="请选择" style="width: 100%">
                <el-option label="普通 (x1)" :value="1" />
                <el-option label="紧急 (x1.5)" :value="2" />
                <el-option label="非常紧急 (x2)" :value="3" />
              </el-select>
              <div class="form-tip">显示任务紧急程度</div>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider content-position="left">其他信息</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="服务地点" prop="location">
              <el-input
                v-model="form.location"
                placeholder="请输入服务地点"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="可接单人数" prop="maxAcceptCount">
              <el-input-number
                v-model="form.maxAcceptCount"
                :min="1"
                :max="10"
                :step="1"
                style="width: 100%"
              />
              <div class="form-tip">默认1人，多人任务可增加</div>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="联系方式">
          <el-input
            v-model="form.contactPhone"
            placeholder="请输入联系电话"
          />
        </el-form-item>
        
        <el-form-item>
          <div class="form-actions">
            <el-button size="large" @click="goBack">取消</el-button>
            <el-button 
              type="primary" 
              size="large" 
              :loading="loading"
              @click="handleSubmit"
            >
              发布时间期货
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="tips-section">
      <el-card>
        <template #header>
          <div class="tips-header">
            <el-icon color="#e6a23c"><Warning /></el-icon>
            <span>温馨提示</span>
          </div>
        </template>
        <ul class="tips-list">
          <li>
            <strong>什么是时间期货？</strong>
            时间期货是一种预先发布未来日期服务需求的机制，让他人可以提前"抢单"
          </li>
          <li>
            <strong>如何设置时间？</strong>
            请合理设置目标日期和过期时间，让接单者有充足的准备时间
          </li>
          <li>
            <strong>追加悬赏</strong>
            如果任务发布后无人接单，可以随时追加悬赏金额吸引更多人
          </li>
          <li>
            <strong>紧急程度</strong>
            提高紧急程度会让任务在列表中优先显示，吸引更多关注
          </li>
        </ul>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { futureTaskApi } from '@/api'
import { Warning } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  title: '',
  category: '',
  description: '',
  targetDate: null,
  expireDate: null,
  baseReward: 1,
  extraReward: 0,
  urgencyLevel: 1,
  location: '',
  maxAcceptCount: 1,
  contactPhone: ''
})

const rules = {
  title: [
    { required: true, message: '请输入任务标题', trigger: 'blur' },
    { min: 5, max: 50, message: '标题长度应在5-50个字符之间', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择服务分类', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入任务描述', trigger: 'blur' },
    { min: 10, message: '描述至少需要10个字符', trigger: 'blur' }
  ],
  targetDate: [
    { required: true, message: '请选择目标服务日期', trigger: 'change' }
  ],
  baseReward: [
    { required: true, message: '请设置基础报酬', trigger: 'blur' }
  ]
}

function disabledDate(time) {
  return time.getTime() < Date.now() - 8.64e7
}

function goBack() {
  router.push('/future-tasks')
}

async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await ElMessageBox.confirm(
          `确认发布该时间期货任务吗？\n\n标题：${form.title}\n基础报酬：${form.baseReward} 时间币`,
          '确认发布',
          {
            confirmButtonText: '确认发布',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        loading.value = true
        
        const submitData = {
          ...form,
          targetDate: form.targetDate?.toISOString(),
          expireDate: form.expireDate?.toISOString()
        }
        
        const res = await futureTaskApi.create(submitData)
        
        if (res.data.success) {
          ElMessage.success('时间期货发布成功！')
          router.push('/future-tasks')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('发布失败:', error)
          ElMessage.error(error.response?.data?.message || '发布失败，请稍后重试')
        }
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.publish-future-page {
  max-width: 900px;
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

.form-container {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.publish-form {
  max-width: 100%;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 20px;
}

.tips-section {
  margin-top: 30px;
}

.tips-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.tips-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.tips-list li {
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.tips-list li:last-child {
  border-bottom: none;
}

.tips-list li strong {
  color: #303133;
}
</style>
