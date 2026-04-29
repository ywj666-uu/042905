<template>
  <div class="future-tasks-page">
    <div class="page-header">
      <div class="header-content">
        <h1>时间期货</h1>
        <p>发布未来日期的服务需求，提前抢单，增加服务的预期性</p>
      </div>
      <el-button type="primary" @click="goPublish" v-if="userStore.isLoggedIn">
        <el-icon><Plus /></el-icon>
        发布时间期货
      </el-button>
    </div>
    
    <div class="filter-section">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索任务..."
        prefix-icon="Search"
        style="width: 300px"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
        clearable
      />
      <el-select v-model="selectedCategory" placeholder="选择分类" @change="handleCategoryChange" clearable>
        <el-option label="代取快递" value="快递" />
        <el-option label="家政服务" value="家政" />
        <el-option label="代购服务" value="代购" />
        <el-option label="陪伴服务" value="陪伴" />
        <el-option label="技能教学" value="教学" />
        <el-option label="其他服务" value="其他" />
      </el-select>
      <el-radio-group v-model="taskStatus" @change="fetchTasks">
        <el-radio-button value="all">全部</el-radio-button>
        <el-radio-button value="open">可抢单</el-radio-button>
        <el-radio-button value="accepted">已接走</el-radio-button>
        <el-radio-button value="completed">已完成</el-radio-button>
      </el-radio-group>
    </div>
    
    <el-tabs v-model="activeTab" class="tasks-tabs">
      <el-tab-pane label="全部任务" name="all">
        <div class="task-list">
          <div v-loading="loading" class="task-grid">
            <el-card
              v-for="task in tasks"
              :key="task.id"
              class="task-card"
              shadow="hover"
              @click="goDetail(task.id)"
            >
              <div class="task-header">
                <el-tag :type="getStatusType(task.status)" size="small">
                  {{ getStatusText(task.status) }}
                </el-tag>
                <el-tag v-if="task.urgencyLevel > 1" type="danger" size="small" effect="dark">
                  紧急 x{{ task.urgencyLevel }}
                </el-tag>
              </div>
              <h3 class="task-title">{{ task.title }}</h3>
              <p class="task-description">{{ task.description }}</p>
              <div class="task-meta">
                <div class="meta-item">
                  <el-icon><Timer /></el-icon>
                  <span>目标日期: {{ formatDate(task.targetDate) }}</span>
                </div>
                <div class="meta-item">
                  <el-icon><Location /></el-icon>
                  <span>{{ task.location || '待定' }}</span>
                </div>
              </div>
              <div class="task-footer">
                <div class="reward-info">
                  <span class="base-reward">基础: {{ task.baseReward }} 时间币</span>
                  <span class="extra-reward" v-if="task.extraReward > 0">
                    + 悬赏 {{ task.extraReward }} 时间币
                  </span>
                  <span class="total-reward">
                    总计: {{ task.totalReward }} 时间币
                  </span>
                </div>
                <div class="publisher">
                  <el-avatar :size="24">
                    {{ task.publisher?.nickname?.charAt(0) || task.publisher?.username?.charAt(0) }}
                  </el-avatar>
                  <span>{{ task.publisher?.nickname || task.publisher?.username }}</span>
                </div>
              </div>
            </el-card>
            
            <el-empty v-if="!loading && tasks.length === 0" description="暂无时间期货任务" />
          </div>
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="即将到期" name="upcoming" v-if="userStore.isLoggedIn">
        <div class="upcoming-tasks">
          <div v-loading="loading" class="task-grid">
            <el-card
              v-for="task in upcomingTasks"
              :key="task.id"
              class="task-card urgent"
              shadow="hover"
            >
              <div class="urgent-badge">
                <el-icon><Warning /></el-icon>
                即将到期
              </div>
              <h3 class="task-title">{{ task.title }}</h3>
              <div class="countdown">
                距离目标日期: {{ getDaysRemaining(task.targetDate) }} 天
              </div>
              <div class="task-footer">
                <span class="total-reward">{{ task.totalReward }} 时间币</span>
              </div>
            </el-card>
          </div>
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="我的发布" name="my-published" v-if="userStore.isLoggedIn">
        <div class="task-grid">
          <el-card
            v-for="task in myPublishedTasks"
            :key="task.id"
            class="task-card"
            shadow="hover"
          >
            <div class="task-header">
              <el-tag :type="getStatusType(task.status)" size="small">
                {{ getStatusText(task.status) }}
              </el-tag>
            </div>
            <h3 class="task-title">{{ task.title }}</h3>
            <div class="task-meta">
              <span>接单情况: {{ task.currentAcceptCount }}/{{ task.maxAcceptCount }}</span>
              <span>悬赏: {{ task.extraReward || 0 }} 时间币</span>
            </div>
            <div class="card-actions">
              <el-button size="small" @click="goDetail(task.id)">查看详情</el-button>
              <el-button 
                v-if="task.status === 'open'" 
                size="small" 
                type="primary"
                @click="showIncreaseRewardDialog(task)"
              >
                追加悬赏
              </el-button>
            </div>
          </el-card>
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="我的接单" name="my-accepted" v-if="userStore.isLoggedIn">
        <div class="task-grid">
          <el-card
            v-for="task in myAcceptedTasks"
            :key="task.id"
            class="task-card"
            shadow="hover"
          >
            <div class="task-header">
              <el-tag :type="getStatusType(task.status)" size="small">
                {{ getStatusText(task.status) }}
              </el-tag>
            </div>
            <h3 class="task-title">{{ task.title }}</h3>
            <div class="task-meta">
              <span>目标日期: {{ formatDate(task.targetDate) }}</span>
            </div>
            <div class="card-actions">
              <el-button size="small" @click="goDetail(task.id)">查看详情</el-button>
              <el-button 
                v-if="task.status === 'accepted'" 
                size="small" 
                type="success"
                @click="handleComplete(task)"
              >
                完成任务
              </el-button>
            </div>
          </el-card>
        </div>
      </el-tab-pane>
    </el-tabs>
    
    <el-dialog v-model="showRewardDialog" title="追加悬赏" width="400px">
      <el-form label-position="top">
        <el-form-item label="当前任务">
          <el-input :value="selectedTask?.title" disabled />
        </el-form-item>
        <el-form-item label="当前悬赏">
          <el-input :value="selectedTask?.extraReward || 0" disabled suffix="时间币" />
        </el-form-item>
        <el-form-item label="追加悬赏金额">
          <el-input-number 
            v-model="extraRewardAmount" 
            :min="1" 
            :max="100"
            placeholder="请输入追加的悬赏金额"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRewardDialog = false">取消</el-button>
        <el-button type="primary" @click="handleIncreaseReward">确认追加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { futureTaskApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Timer, Location, Warning, 
  Search, UserFilled
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const activeTab = ref('all')
const searchKeyword = ref('')
const selectedCategory = ref('')
const taskStatus = ref('all')
const tasks = ref([])
const upcomingTasks = ref([])
const myPublishedTasks = ref([])
const myAcceptedTasks = ref([])

const showRewardDialog = ref(false)
const selectedTask = ref(null)
const extraRewardAmount = ref(1)

const statusMap = {
  open: { text: '可抢单', type: 'primary' },
  accepted: { text: '已接走', type: 'warning' },
  completed: { text: '已完成', type: 'success' },
  cancelled: { text: '已取消', type: 'info' },
  expired: { text: '已过期', type: 'danger' }
}

function getStatusText(status) {
  return statusMap[status]?.text || status
}

function getStatusType(status) {
  return statusMap[status]?.type || 'info'
}

function formatDate(dateStr) {
  if (!dateStr) return '待定'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

function getDaysRemaining(targetDate) {
  if (!targetDate) return '?'
  const target = new Date(targetDate)
  const now = new Date()
  const diff = Math.ceil((target - now) / (1000 * 60 * 60 * 24))
  return Math.max(0, diff)
}

function goPublish() {
  router.push('/publish-future')
}

function goDetail(id) {
  router.push(`/future-tasks/${id}`)
}

async function fetchTasks() {
  loading.value = true
  try {
    let res
    if (searchKeyword.value) {
      res = await futureTaskApi.search(searchKeyword.value)
    } else if (selectedCategory.value) {
      res = await futureTaskApi.getByCategory(selectedCategory.value)
    } else if (taskStatus.value === 'all' || taskStatus.value === 'open') {
      res = await futureTaskApi.getOpen()
    }
    
    if (res?.data?.success) {
      tasks.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取任务列表失败:', error)
    ElMessage.error('获取任务列表失败')
  } finally {
    loading.value = false
  }
}

async function fetchUpcomingTasks() {
  try {
    const res = await futureTaskApi.getUpcoming(7)
    if (res.data.success) {
      upcomingTasks.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取即将到期任务失败:', error)
  }
}

async function fetchMyPublishedTasks() {
  try {
    const res = await futureTaskApi.getMyPublished()
    if (res.data.success) {
      myPublishedTasks.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取我的发布失败:', error)
  }
}

async function fetchMyAcceptedTasks() {
  try {
    const res = await futureTaskApi.getMyAccepted()
    if (res.data.success) {
      myAcceptedTasks.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取我的接单失败:', error)
  }
}

function handleSearch() {
  fetchTasks()
}

function handleCategoryChange() {
  fetchTasks()
}

function showIncreaseRewardDialog(task) {
  selectedTask.value = task
  extraRewardAmount.value = 1
  showRewardDialog.value = true
}

async function handleIncreaseReward() {
  if (!selectedTask.value) return
  
  try {
    const res = await futureTaskApi.increaseReward(selectedTask.value.id, extraRewardAmount.value)
    if (res.data.success) {
      ElMessage.success('追加悬赏成功')
      showRewardDialog.value = false
      fetchMyPublishedTasks()
    }
  } catch (error) {
    console.error('追加悬赏失败:', error)
    ElMessage.error(error.response?.data?.message || '追加悬赏失败')
  }
}

async function handleComplete(task) {
  try {
    await ElMessageBox.confirm('确认已完成该任务吗？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await futureTaskApi.complete(task.id)
    if (res.data.success) {
      ElMessage.success('任务已完成，时间币已转账')
      fetchMyAcceptedTasks()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成任务失败:', error)
      ElMessage.error(error.response?.data?.message || '完成任务失败')
    }
  }
}

onMounted(() => {
  fetchTasks()
  fetchUpcomingTasks()
  if (userStore.isLoggedIn) {
    fetchMyPublishedTasks()
    fetchMyAcceptedTasks()
  }
})
</script>

<style scoped>
.future-tasks-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h1 {
  color: #fff;
  font-size: 28px;
  margin: 0 0 10px 0;
}

.header-content p {
  color: rgba(255, 255, 255, 0.8);
  margin: 0;
}

.filter-section {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  flex-wrap: wrap;
  align-items: center;
}

.tasks-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.task-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.task-card {
  cursor: pointer;
  transition: all 0.3s;
}

.task-card:hover {
  transform: translateY(-4px);
}

.task-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.task-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 10px 0;
  color: #303133;
}

.task-description {
  color: #606266;
  margin: 0 0 15px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.task-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 15px;
  font-size: 14px;
  color: #909399;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.reward-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.base-reward {
  font-size: 13px;
  color: #909399;
}

.extra-reward {
  font-size: 13px;
  color: #f56c6c;
  font-weight: 500;
}

.total-reward {
  font-size: 16px;
  font-weight: bold;
  color: #409eff;
}

.publisher {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #606266;
}

.urgent {
  border: 2px solid #f56c6c;
}

.urgent-badge {
  background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%);
  color: #fff;
  padding: 5px 15px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 10px;
}

.countdown {
  color: #f56c6c;
  font-weight: 500;
  margin: 10px 0;
}

.card-actions {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}
</style>
