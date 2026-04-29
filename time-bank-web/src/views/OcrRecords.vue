<template>
  <div class="ocr-records-page">
    <div class="page-header">
      <div class="header-content">
        <h1>OCR凭证管理</h1>
        <p>上传服务现场照片，自动识别并生成服务凭证，简化核销流程</p>
      </div>
      <el-button type="primary" @click="showUploadDialog">
        <el-icon><Upload /></el-icon>
        上传凭证
      </el-button>
    </div>
    
    <div class="info-section">
      <el-alert
        title="什么是OCR凭证？"
        type="info"
        :closable="false"
        show-icon
      >
        <template #default>
          <ul class="alert-list">
            <li><strong>自动识别</strong>：上传服务现场照片，系统自动识别订单编号、服务日期、地点等信息</li>
            <li><strong>简化核销</strong>：识别后的凭证可作为服务完成的依据，无需手动填写</li>
            <li><strong>支持格式</strong>：JPG、PNG、GIF、BMP，单张图片不超过5MB</li>
          </ul>
        </template>
      </el-alert>
    </div>
    
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-icon all">
              <el-icon :size="28"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.total || 0 }}</span>
              <span class="stat-label">总记录数</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-icon success">
              <el-icon :size="28"><Check /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.success || 0 }}</span>
              <span class="stat-label">识别成功</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-icon verified">
              <el-icon :size="28"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.verified || 0 }}</span>
              <span class="stat-label">已审核</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-icon pending">
              <el-icon :size="28"><Loading /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.pending || 0 }}</span>
              <span class="stat-label">处理中</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <el-tabs v-model="activeTab" class="records-tabs">
      <el-tab-pane label="全部记录" name="all">
        <el-table :data="records" v-loading="loading" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="图片预览" width="120">
            <template #default="{ row }">
              <el-image
                :src="row.imageUrl"
                :preview-src-list="[row.imageUrl]"
                fit="cover"
                style="width: 80px; height: 60px; border-radius: 4px;"
              />
            </template>
          </el-table-column>
          <el-table-column prop="status" label="识别状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="识别内容" min-width="200">
            <template #default="{ row }">
              <div v-if="row.extractedText" class="extracted-text">
                {{ row.extractedText.length > 100 ? row.extractedText.substring(0, 100) + '...' : row.extractedText }}
              </div>
              <div v-else class="empty-text">
                暂无识别结果
              </div>
            </template>
          </el-table-column>
          <el-table-column label="审核状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getVerificationType(row.verificationStatus)" size="small">
                {{ getVerificationText(row.verificationStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" width="160">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="viewDetail(row)">查看</el-button>
              <el-button 
                v-if="row.status === 'failed'" 
                size="small" 
                type="primary"
                @click="handleRetry(row)"
              >
                重试
              </el-button>
              <el-button 
                size="small" 
                type="danger"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      
      <el-tab-pane label="处理中" name="pending">
        <el-table :data="pendingRecords" v-loading="loading" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="图片预览" width="100">
            <template #default="{ row }">
              <el-image
                :src="row.imageUrl"
                fit="cover"
                style="width: 60px; height: 40px; border-radius: 4px;"
              />
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态">
            <template #default="{ row }">
              <el-tag type="warning" size="small">处理中</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      
      <el-tab-pane label="待审核" name="pending-verify">
        <el-table :data="pendingVerifyRecords" v-loading="loading" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="图片预览" width="100">
            <template #default="{ row }">
              <el-image
                :src="row.imageUrl"
                :preview-src-list="[row.imageUrl]"
                fit="cover"
                style="width: 60px; height: 40px; border-radius: 4px;"
              />
            </template>
          </el-table-column>
          <el-table-column label="识别内容" min-width="200">
            <template #default="{ row }">
              {{ row.extractedText?.substring(0, 80) || '暂无' }}
            </template>
          </el-table-column>
          <el-table-column label="置信度" width="100">
            <template #default="{ row }">
              <el-progress 
                :percentage="(row.confidence || 0) * 100" 
                :stroke-width="10"
                :color="getConfidenceColor(row.confidence)"
              />
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="上传时间">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
    
    <el-dialog v-model="showUpload" title="上传凭证图片" width="600px">
      <el-form label-position="top">
        <el-form-item label="关联订单（可选）">
          <el-input
            v-model="uploadForm.orderId"
            placeholder="请输入关联的订单ID"
          />
        </el-form-item>
        <el-form-item label="上传图片">
          <el-upload
            class="upload-demo"
            drag
            :auto-upload="false"
            :on-change="handleFileChange"
            :before-upload="beforeUpload"
            :limit="1"
            accept=".jpg,.jpeg,.png,.gif,.bmp"
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                只能上传 jpg/png/gif/bmp 文件，且不超过 5MB
              </div>
            </template>
          </el-upload>
          <div v-if="uploadForm.imageUrl" class="image-preview">
            <img :src="uploadForm.imageUrl" alt="预览" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showUpload = false">取消</el-button>
        <el-button type="primary" @click="handleUpload" :loading="uploading">
          提交识别
        </el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="showDetail" title="凭证详情" width="700px">
      <div v-if="selectedRecord">
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="detail-image">
              <el-image
                :src="selectedRecord.imageUrl"
                :preview-src-list="[selectedRecord.imageUrl]"
                fit="contain"
                style="width: 100%; height: 300px; border-radius: 8px;"
              />
            </div>
          </el-col>
          <el-col :span="12">
            <div class="detail-info">
              <div class="info-item">
                <span class="label">识别状态:</span>
                <el-tag :type="getStatusType(selectedRecord.status)" size="small">
                  {{ getStatusText(selectedRecord.status) }}
                </el-tag>
              </div>
              <div class="info-item">
                <span class="label">审核状态:</span>
                <el-tag :type="getVerificationType(selectedRecord.verificationStatus)" size="small">
                  {{ getVerificationText(selectedRecord.verificationStatus) }}
                </el-tag>
              </div>
              <div class="info-item" v-if="selectedRecord.confidence != null">
                <span class="label">识别置信度:</span>
                <span>{{ (selectedRecord.confidence * 100).toFixed(1) }}%</span>
              </div>
              <div class="info-item">
                <span class="label">上传时间:</span>
                <span>{{ formatTime(selectedRecord.createdAt) }}</span>
              </div>
            </div>
          </el-col>
        </el-row>
        
        <el-divider>识别结果</el-divider>
        
        <div class="extracted-content">
          <h4>提取的文本:</h4>
          <div class="text-box">
            <pre>{{ selectedRecord.extractedText || '暂无识别结果' }}</pre>
          </div>
          
          <h4 v-if="selectedRecord.recognizedContent">识别的关键信息:</h4>
          <div v-if="selectedRecord.recognizedContent" class="recognized-info">
            <el-tag v-for="item in parseRecognizedContent(selectedRecord.recognizedContent)" :key="item.key" class="info-tag">
              {{ item.key }}: {{ item.value }}
            </el-tag>
          </div>
        </div>
        
        <el-divider v-if="selectedRecord.verifiedBy">审核信息</el-divider>
        <div v-if="selectedRecord.verifiedBy" class="verification-info">
          <div class="info-item">
            <span class="label">审核人:</span>
            <span>{{ selectedRecord.verifiedBy?.nickname || selectedRecord.verifiedBy?.username }}</span>
          </div>
          <div class="info-item">
            <span class="label">审核时间:</span>
            <span>{{ formatTime(selectedRecord.verifiedAt) }}</span>
          </div>
          <div class="info-item" v-if="selectedRecord.verificationResult">
            <span class="label">审核结果:</span>
            <span>{{ selectedRecord.verificationResult }}</span>
          </div>
        </div>
        
        <div v-if="selectedRecord.errorMessage" class="error-info">
          <el-alert :title="selectedRecord.errorMessage" type="error" :closable="false" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ocrRecordApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Upload, Document, Check, CircleCheck, Loading,
  UploadFilled, Timer
} from '@element-plus/icons-vue'

const loading = ref(false)
const uploading = ref(false)
const activeTab = ref('all')
const showUpload = ref(false)
const showDetail = ref(false)

const records = ref([])
const pendingRecords = ref([])
const pendingVerifyRecords = ref([])
const selectedRecord = ref(null)

const stats = reactive({
  total: 0,
  success: 0,
  verified: 0,
  pending: 0
})

const uploadForm = reactive({
  orderId: '',
  imageUrl: ''
})

const statusMap = {
  pending: { text: '处理中', type: 'warning' },
  success: { text: '识别成功', type: 'success' },
  failed: { text: '识别失败', type: 'danger' }
}

const verificationMap = {
  pending: { text: '待审核', type: 'warning' },
  verified: { text: '已通过', type: 'success' },
  rejected: { text: '已驳回', type: 'danger' }
}

function getStatusType(status) {
  return statusMap[status]?.type || 'info'
}

function getStatusText(status) {
  return statusMap[status]?.text || status
}

function getVerificationType(status) {
  return verificationMap[status]?.type || 'info'
}

function getVerificationText(status) {
  return verificationMap[status]?.text || status
}

function getConfidenceColor(confidence) {
  if (confidence >= 0.8) return '#67c23a'
  if (confidence >= 0.6) return '#e6a23c'
  return '#f56c6c'
}

function formatTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleString('zh-CN')
}

function parseRecognizedContent(content) {
  if (!content) return []
  return content.split(';').filter(Boolean).map(item => {
    const [key, ...values] = item.split(':')
    return {
      key: key?.trim(),
      value: values.join(':')?.trim()
    }
  })
}

function showUploadDialog() {
  uploadForm.orderId = ''
  uploadForm.imageUrl = ''
  showUpload.value = true
}

function handleFileChange(file) {
  const reader = new FileReader()
  reader.onload = (e) => {
    uploadForm.imageUrl = e.target?.result || ''
  }
  if (file.raw) {
    reader.readAsDataURL(file.raw)
  }
}

function beforeUpload(file) {
  const isImage = /\.(jpg|jpeg|png|gif|bmp)$/i.test(file.name)
  const isLt5M = file.size / 1024 / 1024 < 5
  
  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

async function handleUpload() {
  if (!uploadForm.imageUrl) {
    ElMessage.warning('请先选择要上传的图片')
    return
  }
  
  uploading.value = true
  try {
    const imageUrl = uploadForm.imageUrl || `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=service%20receipt%20document&image_size=square_hd`
    
    const data = {
      imageUrl,
      orderId: uploadForm.orderId || undefined
    }
    
    const res = await ocrRecordApi.create(data)
    
    if (res.data.success) {
      ElMessage.success('图片已上传，正在识别中...')
      showUpload.value = false
      fetchRecords()
    }
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error(error.response?.data?.message || '上传失败')
  } finally {
    uploading.value = false
  }
}

function viewDetail(record) {
  selectedRecord.value = record
  showDetail.value = true
}

async function handleRetry(record) {
  try {
    await ElMessageBox.confirm('确定要重试识别吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await ocrRecordApi.retry(record.id)
    if (res.data.success) {
      ElMessage.success('已提交重试，请稍后刷新查看结果')
      fetchRecords()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  }
}

async function handleDelete(record) {
  try {
    await ElMessageBox.confirm('确定要删除该记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await ocrRecordApi.delete(record.id)
    ElMessage.success('删除成功')
    fetchRecords()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}

async function fetchRecords() {
  loading.value = true
  try {
    const res = await ocrRecordApi.getMy()
    if (res.data.success) {
      records.value = res.data.data || []
      
      stats.total = records.value.length
      stats.success = records.value.filter(r => r.status === 'success').length
      stats.verified = records.value.filter(r => r.verificationStatus === 'verified').length
      stats.pending = records.value.filter(r => r.status === 'pending').length
      
      pendingRecords.value = records.value.filter(r => r.status === 'pending')
      pendingVerifyRecords.value = records.value.filter(r => r.verificationStatus === 'pending' && r.status === 'success')
    }
  } catch (error) {
    console.error('获取记录失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchRecords()
})
</script>

<style scoped>
.ocr-records-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-content h1 {
  font-size: 24px;
  margin: 0 0 8px 0;
  color: #303133;
}

.header-content p {
  color: #909399;
  margin: 0;
}

.info-section {
  margin-bottom: 20px;
}

.alert-list {
  list-style: none;
  padding: 0;
  margin: 10px 0 0 0;
}

.alert-list li {
  padding: 5px 0;
  font-size: 14px;
}

.stats-section {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon.all {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.stat-icon.success {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.stat-icon.verified {
  background: rgba(16, 185, 129, 0.1);
  color: #10b981;
}

.stat-icon.pending {
  background: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.records-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 15px;
}

.extracted-text {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
}

.empty-text {
  font-size: 13px;
  color: #c0c4cc;
}

.image-preview {
  margin-top: 15px;
  text-align: center;
}

.image-preview img {
  max-width: 300px;
  max-height: 200px;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
}

.detail-image {
  border-radius: 8px;
  overflow: hidden;
}

.detail-info {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.info-item .label {
  color: #909399;
  min-width: 80px;
}

.extracted-content {
  padding: 10px 0;
}

.extracted-content h4 {
  font-size: 15px;
  font-weight: 600;
  margin: 0 0 10px 0;
  color: #303133;
}

.text-box {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 15px;
}

.text-box pre {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}

.recognized-info {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.info-tag {
  font-size: 13px;
}

.verification-info, .error-info {
  padding: 10px 0;
}
</style>
