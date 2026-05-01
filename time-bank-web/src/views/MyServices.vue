<template>
  <div class="my-services-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>我的服务</h2>
          <el-button type="primary" @click="$router.push('/publish-service')">
            <el-icon><Plus /></el-icon>
            发布新服务
          </el-button>
        </div>
      </template>
      
      <el-empty v-if="services.length === 0" description="暂无服务，快去发布一个吧！" />
      
      <el-table v-else :data="services" style="width: 100%">
        <el-table-column prop="title" label="服务标题" min-width="200">
          <template #default="scope">
            <span style="cursor: pointer; color: #409eff" @click="viewDetail(scope.row.id)">
              {{ scope.row.title }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="100">
          <template #default="scope">
            <el-tag :type="getCategoryTagType(scope.row.category)" size="small">
              {{ scope.row.category }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="timePrice" label="价格" width="100">
          <template #default="scope">
            <span class="price">{{ scope.row.timePrice }} 小时</span>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 'available'"
              type="primary"
              size="small"
              plain
              @click="editService(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="scope.row.status === 'available'"
              type="danger"
              size="small"
              plain
              @click="deleteService(scope.row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog
      v-model="editDialogVisible"
      title="编辑服务"
      width="600px"
    >
      <el-form
        ref="formRef"
        :model="editForm"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="服务标题" prop="title">
          <el-input v-model="editForm.title" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="服务分类" prop="category">
          <el-select v-model="editForm.category" style="width: 100%">
            <el-option label="代购跑腿" value="代购跑腿" />
            <el-option label="陪伴服务" value="陪伴服务" />
            <el-option label="技能教学" value="技能教学" />
            <el-option label="日常帮助" value="日常帮助" />
            <el-option label="其他服务" value="其他服务" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间价格" prop="timePrice">
          <el-input-number
            v-model="editForm.timePrice"
            :min="0.5"
            :step="0.5"
            :precision="1"
          />
          <span class="unit">小时</span>
        </el-form-item>
        <el-form-item label="服务地区" prop="location">
          <el-input v-model="editForm.location" placeholder="请输入服务地区" />
        </el-form-item>
        <el-form-item label="联系方式" prop="contactInfo">
          <el-input v-model="editForm.contactInfo" placeholder="请输入联系方式" />
        </el-form-item>
        <el-form-item label="服务描述" prop="description">
          <el-input
            v-model="editForm.description"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="submitEdit">
          保存修改
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { serviceApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const services = ref([])
const editDialogVisible = ref(false)
const editLoading = ref(false)
const currentServiceId = ref(null)

const editForm = reactive({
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

onMounted(async () => {
  await fetchServices()
})

async function fetchServices() {
  try {
    const res = await serviceApi.getMy()
    if (res.data.success) {
      services.value = res.data.data
    }
  } catch (error) {
    console.error('获取服务列表失败:', error)
  }
}

function viewDetail(id) {
  router.push(`/services/${id}`)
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

function getStatusType(status) {
  return status === 'available' ? 'success' : 'info'
}

function getStatusText(status) {
  return status === 'available' ? '上架中' : '已删除'
}

function editService(service) {
  currentServiceId.value = service.id
  editForm.title = service.title
  editForm.category = service.category
  editForm.timePrice = service.timePrice
  editForm.location = service.location || ''
  editForm.contactInfo = service.contactInfo || ''
  editForm.description = service.description || ''
  editDialogVisible.value = true
}

async function submitEdit() {
  editLoading.value = true
  try {
    const res = await serviceApi.update(currentServiceId.value, editForm)
    if (res.data.success) {
      ElMessage.success('更新成功')
      editDialogVisible.value = false
      fetchServices()
    }
  } catch (error) {
    console.error('更新失败:', error)
  } finally {
    editLoading.value = false
  }
}

async function deleteService(id) {
  try {
    await ElMessageBox.confirm('确定删除该服务吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await serviceApi.delete(id)
    if (res.data.success) {
      ElMessage.success('删除成功')
      fetchServices()
    }
  } catch {}
}
</script>

<style scoped>
.my-services-page {
  padding: 20px;
  max-width: 1200px;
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

.price {
  color: #f56c6c;
  font-weight: bold;
}

.unit {
  margin-left: 10px;
  color: #606266;
}
</style>
