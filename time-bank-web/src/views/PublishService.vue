<template>
  <div class="publish-service-page">
    <el-card class="publish-card">
      <template #header>
        <h2>发布服务</h2>
      </template>
      
      <el-form
        ref="formRef"
        :model="serviceForm"
        :rules="rules"
        label-width="120px"
        class="publish-form"
      >
        <el-form-item label="服务标题" prop="title">
          <el-input
            v-model="serviceForm.title"
            placeholder="请输入服务标题（简洁明了）"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="服务分类" prop="category">
          <el-select v-model="serviceForm.category" placeholder="请选择服务分类" style="width: 100%">
            <el-option label="代购跑腿" value="代购跑腿" />
            <el-option label="陪伴服务" value="陪伴服务" />
            <el-option label="技能教学" value="技能教学" />
            <el-option label="日常帮助" value="日常帮助" />
            <el-option label="其他服务" value="其他服务" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="时间价格" prop="timePrice">
          <el-input-number
            v-model="serviceForm.timePrice"
            :min="0.5"
            :step="0.5"
            :precision="1"
            placeholder="请输入时间价格"
          />
          <span class="unit">小时</span>
        </el-form-item>
        
        <el-form-item label="服务地区" prop="location">
          <el-input
            v-model="serviceForm.location"
            placeholder="请输入服务地区（如：北京市朝阳区）"
          />
        </el-form-item>
        
        <el-form-item label="联系方式" prop="contactInfo">
          <el-input
            v-model="serviceForm.contactInfo"
            placeholder="请输入联系方式（电话、微信等）"
          />
        </el-form-item>
        
        <el-form-item label="服务描述" prop="description">
          <el-input
            v-model="serviceForm.description"
            type="textarea"
            :rows="6"
            placeholder="请详细描述您能提供的服务内容"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            @click="handlePublish"
          >
            发布服务
          </el-button>
          <el-button size="large" @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { serviceApi } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const serviceForm = reactive({
  title: '',
  category: '',
  timePrice: 1,
  location: '',
  contactInfo: '',
  description: ''
})

const rules = {
  title: [
    { required: true, message: '请输入服务标题', trigger: 'blur' },
    { min: 5, max: 50, message: '标题长度应在5-50个字符之间', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择服务分类', trigger: 'change' }
  ],
  timePrice: [
    { required: true, message: '请输入时间价格', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入服务描述', trigger: 'blur' },
    { min: 20, message: '服务描述至少20个字符', trigger: 'blur' }
  ]
}

async function handlePublish() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    const res = await serviceApi.create(serviceForm)
    if (res.data.success) {
      ElMessage.success('发布成功！')
      router.push('/my-services')
    }
  } catch (error) {
    console.error('发布服务失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.publish-service-page {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.publish-card :deep(.el-card__header) h2 {
  margin: 0;
  font-size: 20px;
}

.publish-form {
  max-width: 600px;
}

.unit {
  margin-left: 10px;
  color: #606266;
}
</style>
