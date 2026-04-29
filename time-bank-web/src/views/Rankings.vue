<template>
  <div class="rankings-page">
    <el-row :gutter="30">
      <el-col :span="12">
        <el-card class="ranking-card">
          <template #header>
            <div class="card-header">
              <h2><el-icon :size="24" color="#f56c6c"><Trophy /></el-icon> 时间余额排行榜</h2>
            </div>
          </template>
          
          <el-empty v-if="timeBalanceRanking.length === 0" description="暂无数据" />
          
          <div v-else class="ranking-list">
            <div
              v-for="(user, index) in timeBalanceRanking"
              :key="user.id"
              class="ranking-item"
              :class="`rank-${index + 1}`"
            >
              <div class="rank-number">
                <template v-if="index < 3">
                  <el-icon v-if="index === 0" :size="28" color="#ffd700"><Medal /></el-icon>
                  <el-icon v-if="index === 1" :size="28" color="#c0c0c0"><Medal /></el-icon>
                  <el-icon v-if="index === 2" :size="28" color="#cd7f32"><Medal /></el-icon>
                </template>
                <span v-else>{{ index + 1 }}</span>
              </div>
              
              <div class="user-info">
                <el-avatar :size="40">
                  {{ (user.nickname || user.username)?.charAt(0) }}
                </el-avatar>
                <div class="user-text">
                  <span class="user-name">{{ user.nickname || user.username }}</span>
                  <span class="user-stats">
                    服务 {{ user.totalServices }} 次 | 信用分 {{ user.creditScore }}
                  </span>
                </div>
              </div>
              
              <div class="ranking-value">
                <span class="value time-coin">{{ user.timeBalance }}</span>
                <span class="unit">小时</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card class="ranking-card">
          <template #header>
            <div class="card-header">
              <h2><el-icon :size="24" color="#e6a23c"><Star /></el-icon> 信用分排行榜</h2>
            </div>
          </template>
          
          <el-empty v-if="creditScoreRanking.length === 0" description="暂无数据" />
          
          <div v-else class="ranking-list">
            <div
              v-for="(user, index) in creditScoreRanking"
              :key="user.id"
              class="ranking-item"
              :class="`rank-${index + 1}`"
            >
              <div class="rank-number">
                <template v-if="index < 3">
                  <el-icon v-if="index === 0" :size="28" color="#ffd700"><Medal /></el-icon>
                  <el-icon v-if="index === 1" :size="28" color="#c0c0c0"><Medal /></el-icon>
                  <el-icon v-if="index === 2" :size="28" color="#cd7f32"><Medal /></el-icon>
                </template>
                <span v-else>{{ index + 1 }}</span>
              </div>
              
              <div class="user-info">
                <el-avatar :size="40">
                  {{ (user.nickname || user.username)?.charAt(0) }}
                </el-avatar>
                <div class="user-text">
                  <span class="user-name">{{ user.nickname || user.username }}</span>
                  <span class="user-stats">
                    服务 {{ user.totalServices }} 次 | 时间币 {{ user.timeBalance }}
                  </span>
                </div>
              </div>
              
              <div class="ranking-value">
                <span class="value credit-score">{{ user.creditScore }}</span>
                <span class="unit">分</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { userApi } from '@/api'

const timeBalanceRanking = ref([])
const creditScoreRanking = ref([])

onMounted(async () => {
  await Promise.all([
    fetchTimeBalanceRanking(),
    fetchCreditScoreRanking()
  ])
})

async function fetchTimeBalanceRanking() {
  try {
    const res = await userApi.getTopByTimeBalance()
    if (res.data.success) {
      timeBalanceRanking.value = res.data.data
    }
  } catch (error) {
    console.error('获取时间余额排行失败:', error)
  }
}

async function fetchCreditScoreRanking() {
  try {
    const res = await userApi.getTopByCreditScore()
    if (res.data.success) {
      creditScoreRanking.value = res.data.data
    }
  } catch (error) {
    console.error('获取信用分排行失败:', error)
  }
}
</script>

<style scoped>
.rankings-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.ranking-card {
  height: 100%;
}

.card-header h2 {
  margin: 0;
  font-size: 18px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.ranking-item {
  display: flex;
  align-items: center;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s;
}

.ranking-item:hover {
  background: #ecf5ff;
}

.ranking-item.rank-1 {
  background: linear-gradient(135deg, rgba(255, 215, 0, 0.1), rgba(255, 215, 0, 0.05));
  border: 1px solid rgba(255, 215, 0, 0.2);
}

.ranking-item.rank-2 {
  background: linear-gradient(135deg, rgba(192, 192, 192, 0.1), rgba(192, 192, 192, 0.05));
  border: 1px solid rgba(192, 192, 192, 0.2);
}

.ranking-item.rank-3 {
  background: linear-gradient(135deg, rgba(205, 127, 50, 0.1), rgba(205, 127, 50, 0.05));
  border: 1px solid rgba(205, 127, 50, 0.2);
}

.rank-number {
  width: 50px;
  text-align: center;
  font-size: 18px;
  font-weight: bold;
  color: #909399;
}

.user-info {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-name {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.user-stats {
  font-size: 12px;
  color: #909399;
}

.ranking-value {
  text-align: right;
}

.ranking-value .value {
  font-size: 22px;
  font-weight: bold;
}

.ranking-value .unit {
  margin-left: 5px;
  color: #909399;
  font-size: 14px;
}

.time-coin {
  color: #f56c6c;
}

.credit-score {
  color: #e6a23c;
}
</style>
