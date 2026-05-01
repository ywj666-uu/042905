<template>
  <div class="fusion-tasks-page">
    <div class="page-header">
      <div class="header-content">
        <h1>技能融合</h1>
        <p>针对复杂需求支持多人组队接单，自动按权重分配时间币</p>
      </div>
      <el-button type="primary" @click="goPublish" v-if="userStore.isLoggedIn">
        <el-icon><Plus /></el-icon>
        发布融合任务
      </el-button>
    </div>
    
    <el-tabs v-model="activeTab" class="main-tabs">
      <el-tab-pane label="招募中" name="recruiting">
        <div class="task-grid" v-loading="loading">
          <el-card
            v-for="task in recruitingTasks"
            :key="task.id"
            class="task-card"
            shadow="hover"
          >
            <div class="task-status-badge">
              <el-tag type="primary" effect="dark">招募中</el-tag>
            </div>
            <h3 class="task-title">{{ task.title }}</h3>
            <p class="task-description">{{ task.description }}</p>
            
            <div class="skill-requirements" v-if="task.skillRequirements?.length">
              <span class="label">需要技能:</span>
              <el-tag 
                v-for="skill in task.skillRequirements" 
                :key="skill.id"
                size="small"
                :type="skill.priority > 1 ? 'danger' : 'warning'"
              >
                {{ skill.skillName }} (优先级: {{ skill.priority }})
              </el-tag>
            </div>
            
            <div class="task-info">
              <div class="info-item">
                <el-icon><User /></el-icon>
                <span>成员: {{ task.currentMembers }}/{{ task.maxMembers }}</span>
              </div>
              <div class="info-item">
                <el-icon><Coin /></el-icon>
                <span>总报酬: {{ task.totalReward }} 时间币</span>
              </div>
            </div>
            
            <el-progress 
              :percentage="(task.currentMembers / task.maxMembers) * 100"
              :stroke-width="8"
              :color="getProgressColor(task)"
              style="margin: 15px 0"
            />
            
            <div class="card-actions">
              <el-button size="small" @click="goDetail(task.id)">查看详情</el-button>
              <el-button 
                v-if="userStore.isLoggedIn && task.status === 'recruiting'" 
                size="small" 
                type="primary"
                @click="handleJoin(task)"
              >
                加入任务
              </el-button>
            </div>
          </el-card>
          
          <el-empty v-if="!loading && recruitingTasks.length === 0" description="暂无招募中的任务" />
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="进行中" name="active">
        <div class="task-grid" v-loading="loading">
          <el-card
            v-for="task in activeTasks"
            :key="task.id"
            class="task-card active-task"
            shadow="hover"
          >
            <div class="task-status-badge">
              <el-tag type="warning" effect="dark">进行中</el-tag>
            </div>
            <h3 class="task-title">{{ task.title }}</h3>
            <div class="task-info">
              <div class="info-item">
                <el-icon><User /></el-icon>
                <span>成员: {{ task.currentMembers }} 人</span>
              </div>
              <div class="info-item">
                <el-icon><Coin /></el-icon>
                <span>总报酬: {{ task.totalReward }} 时间币</span>
              </div>
            </div>
            <div class="card-actions">
              <el-button size="small" @click="goDetail(task.id)">查看详情</el-button>
            </div>
          </el-card>
          
          <el-empty v-if="!loading && activeTasks.length === 0" description="暂无进行中的任务" />
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="我的任务" name="my" v-if="userStore.isLoggedIn">
        <el-tabs v-model="myTab" type="card">
          <el-tab-pane label="我发布的" name="published">
            <div class="task-grid">
              <el-card
                v-for="task in myPublishedTasks"
                :key="task.id"
                class="task-card"
                shadow="hover"
              >
                <div class="task-status-badge">
                  <el-tag :type="getTaskStatusType(task.status)">
                    {{ getTaskStatusText(task.status) }}
                  </el-tag>
                </div>
                <h3 class="task-title">{{ task.title }}</h3>
                <div class="task-info">
                  <span>成员: {{ task.currentMembers }}/{{ task.maxMembers }}</span>
                  <span>总报酬: {{ task.totalReward }} 时间币</span>
                </div>
                <div class="card-actions">
                  <el-button size="small" @click="goDetail(task.id)">查看详情</el-button>
                  <el-button 
                    v-if="task.status === 'recruiting'" 
                    size="small" 
                    type="primary"
                    @click="handleStart(task)"
                    :disabled="task.currentMembers < task.minMembers"
                  >
                    开始任务
                  </el-button>
                  <el-button 
                    v-if="task.status === 'in_progress'" 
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
          
          <el-tab-pane label="我参与的" name="joined">
            <div class="task-grid">
              <el-card
                v-for="member in myJoinedTasks"
                :key="member.id"
                class="task-card"
                shadow="hover"
              >
                <div class="task-status-badge">
                  <el-tag :type="getTaskStatusType(member.fusionTask?.status)">
                    {{ getTaskStatusText(member.fusionTask?.status) }}
                  </el-tag>
                </div>
                <h3 class="task-title">{{ member.fusionTask?.title }}</h3>
                <div class="task-info">
                  <span>我的权重: {{ member.weight }}</span>
                  <span>预计报酬: {{ member.rewardAmount || '待分配' }}</span>
                </div>
                <div class="card-actions">
                  <el-button size="small" @click="goDetail(member.fusionTask?.id)">查看详情</el-button>
                  <el-button 
                    v-if="member.fusionTask?.status === 'recruiting'" 
                    size="small" 
                    type="danger"
                    @click="handleLeave(member)"
                  >
                    退出任务
                  </el-button>
                </div>
              </el-card>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-tab-pane>
    </el-tabs>
    
    <el-dialog v-model="showJoinDialog" title="加入任务" width="500px">
      <el-form label-position="top" :model="joinForm">
        <el-form-item label="任务名称">
          <el-input :value="selectedTask?.title" disabled />
        </el-form-item>
        <el-form-item label="总报酬">
          <el-input :value="selectedTask?.totalReward" disabled suffix="时间币" />
        </el-form-item>
        <el-form-item label="我的技能贡献">
          <el-input
            v-model="joinForm.skillContribution"
            type="textarea"
            :rows="3"
            placeholder="请描述您能为这个任务贡献什么技能..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showJoinDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmJoin">确认加入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { skillFusionApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, User, Coin } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const activeTab = ref('recruiting')
const myTab = ref('published')
const recruitingTasks = ref([])
const activeTasks = ref([])
const myPublishedTasks = ref([])
const myJoinedTasks = ref([])

const showJoinDialog = ref(false)
const selectedTask = ref(null)
const joinForm = ref({
  skillContribution: ''
})

const taskStatusMap = {
  recruiting: { text: '招募中', type: 'primary' },
  in_progress: { text: '进行中', type: 'warning' },
  completed: { text: '已完成', type: 'success' },
  cancelled: { text: '已取消', type: 'info' }
}

function getTaskStatusText(status) {
  return taskStatusMap[status]?.text || status
}

function getTaskStatusType(status) {
  return taskStatusMap[status]?.type || 'info'
}

function getProgressColor(task) {
  const ratio = task.currentMembers / task.maxMembers
  if (ratio >= 1) return '#67c23a'
  if (ratio >= 0.5) return '#e6a23c'
  return '#409eff'
}

function goPublish() {
  router.push('/publish-fusion')
}

function goDetail(id) {
  if (id) router.push(`/fusion-tasks/${id}`)
}

async function fetchRecruitingTasks() {
  loading.value = true
  try {
    const res = await skillFusionApi.getRecruiting()
    if (res.data.success) {
      recruitingTasks.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取招募任务失败:', error)
  } finally {
    loading.value = false
  }
}

async function fetchActiveTasks() {
  try {
    const res = await skillFusionApi.getActive()
    if (res.data.success) {
      activeTasks.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取进行中任务失败:', error)
  }
}

async function fetchMyPublishedTasks() {
  try {
    const res = await skillFusionApi.getMyPublished()
    if (res.data.success) {
      myPublishedTasks.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取我发布的任务失败:', error)
  }
}

async function fetchMyJoinedTasks() {
  try {
    const res = await skillFusionApi.getMyJoined()
    if (res.data.success) {
      myJoinedTasks.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取我参与的任务失败:', error)
  }
}

function handleJoin(task) {
  selectedTask.value = task
  joinForm.value.skillContribution = ''
  showJoinDialog.value = true
}

async function confirmJoin() {
  if (!selectedTask.value) return
  
  try {
    const res = await skillFusionApi.join(selectedTask.value.id, {
      skillContribution: joinForm.value.skillContribution
    })
    if (res.data.success) {
      ElMessage.success('加入任务成功')
      showJoinDialog.value = false
      fetchRecruitingTasks()
      fetchMyJoinedTasks()
    }
  } catch (error) {
    console.error('加入任务失败:', error)
    ElMessage.error(error.response?.data?.message || '加入任务失败')
  }
}

async function handleLeave(member) {
  try {
    await ElMessageBox.confirm('确定要退出该任务吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await skillFusionApi.leave(member.fusionTask?.id)
    if (res.data.success) {
      ElMessage.success('已退出任务')
      fetchRecruitingTasks()
      fetchMyJoinedTasks()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('退出任务失败:', error)
      ElMessage.error(error.response?.data?.message || '退出任务失败')
    }
  }
}

async function handleStart(task) {
  try {
    await ElMessageBox.confirm('确定要开始该任务吗？开始后将无法再添加新成员。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await skillFusionApi.start(task.id)
    if (res.data.success) {
      ElMessage.success('任务已启动')
      fetchMyPublishedTasks()
      fetchRecruitingTasks()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('启动任务失败:', error)
      ElMessage.error(error.response?.data?.message || '启动任务失败')
    }
  }
}

async function handleComplete(task) {
  try {
    await ElMessageBox.confirm('确定要完成该任务吗？完成后将按权重分配时间币。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await skillFusionApi.complete(task.id)
    if (res.data.success) {
      ElMessage.success('任务已完成，时间币已按权重分配')
      fetchMyPublishedTasks()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成任务失败:', error)
      ElMessage.error(error.response?.data?.message || '完成任务失败')
    }
  }
}

onMounted(() => {
  fetchRecruitingTasks()
  fetchActiveTasks()
  if (userStore.isLoggedIn) {
    fetchMyPublishedTasks()
    fetchMyJoinedTasks()
  }
})
</script>

<style scoped>
.fusion-tasks-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  background: linear-gradient(135deg, #06b6d4 0%, #3b82f6 100%);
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

.main-tabs {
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
  transition: all 0.3s;
}

.task-card:hover {
  transform: translateY(-4px);
}

.active-task {
  border-left: 4px solid #e6a23c;
}

.task-status-badge {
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
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.skill-requirements {
  margin-bottom: 15px;
}

.skill-requirements .label {
  font-size: 14px;
  color: #909399;
  margin-right: 10px;
}

.task-info {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.card-actions {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}
</style>
