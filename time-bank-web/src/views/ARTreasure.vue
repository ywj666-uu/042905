<template>
  <div class="ar-treasure-page">
    <div class="page-header">
      <h1>AR 实景寻宝捐赠</h1>
      <p>通过AR游戏寻找虚拟宝藏，完成闲置物品捐赠，获得时间币奖励！</p>
    </div>

    <div v-if="!userStore.isLoggedIn" class="login-prompt">
      <el-card>
        <el-empty description="请登录后参与AR寻宝">
          <router-link to="/login" class="el-button el-button--primary">立即登录</router-link>
        </el-empty>
      </el-card>
    </div>

    <div v-else>
      <el-tabs v-model="activeTab" class="treasure-tabs">
        <el-tab-pane label="寻宝活动" name="hunts">
          <div class="action-bar">
            <el-button type="primary" @click="showCreateDialog = true">
              <el-icon><Plus /></el-icon>
              创建寻宝捐赠
            </el-button>
            <el-button @click="fetchActiveHunts">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>

          <div class="hunts-list" v-if="activeHunts.length > 0">
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12" :md="8" v-for="hunt in activeHunts" :key="hunt.id">
                <el-card class="hunt-card" @click="enterHunt(hunt)">
                  <div class="hunt-status" :class="hunt.status.toLowerCase()">
                    {{ getStatusLabel(hunt.status) }}
                  </div>
                  <div class="hunt-content">
                    <h3 class="hunt-name">{{ hunt.name }}</h3>
                    <p class="hunt-desc">{{ hunt.description || '暂无描述' }}</p>
                    <div class="hunt-meta">
                      <span class="meta-item">
                        <el-icon><Location /></el-icon>
                        {{ hunt.city || '未知城市' }}
                      </span>
                      <span class="meta-item">
                        <el-icon><Coin /></el-icon>
                        基础奖励: {{ hunt.rewardPerTreasureBase || 5 }} 时间币
                      </span>
                    </div>
                    <div class="hunt-progress">
                      <el-progress :percentage="calculateProgress(hunt)" :status="hunt.status === 'COMPLETED' ? 'success' : ''" />
                      <span class="progress-text">
                        {{ hunt.treasuresFoundCount || 0 }} / {{ hunt.totalTreasuresCount || 0 }} 宝藏已发现
                      </span>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <el-empty v-else description="暂无活动中的寻宝活动" />
        </el-tab-pane>

        <el-tab-pane label="我的宝藏" name="my-treasures">
          <div v-if="myFoundTreasures.length > 0" class="treasures-grid">
            <el-row :gutter="20">
              <el-col :xs="12" :sm="8" :md="6" v-for="treasure in myFoundTreasures" :key="treasure.id">
                <el-card class="treasure-card">
                  <div class="treasure-icon" :class="treasure.rarity.toLowerCase()">
                    <el-icon :size="48">{{ getTreasureIcon(treasure.treasureType) }}</el-icon>
                  </div>
                  <div class="treasure-info">
                    <h4>{{ treasure.name }}</h4>
                    <span class="rarity-tag" :class="treasure.rarity.toLowerCase()">
                      {{ getRarityLabel(treasure.rarity) }}
                    </span>
                    <p class="reward-text">+{{ treasure.rewardAmount }} 时间币</p>
                    <p class="found-time">{{ formatTime(treasure.foundAt) }}</p>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          <el-empty v-else description="还没有发现任何宝藏，快去参与寻宝活动吧！" />
        </el-tab-pane>

        <el-tab-pane label="我创建的" name="my-hunts">
          <div v-if="myCreatedHunts.length > 0">
            <el-table :data="myCreatedHunts" style="width: 100%">
              <el-table-column prop="name" label="活动名称" />
              <el-table-column prop="city" label="城市" />
              <el-table-column prop="status" label="状态">
                <template #default="scope">
                  <el-tag :type="getStatusTagType(scope.row.status)">
                    {{ getStatusLabel(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="进度">
                <template #default="scope">
                  <span>{{ scope.row.treasuresFoundCount || 0 }} / {{ scope.row.totalTreasuresCount || 0 }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button-group>
                    <el-button size="small" type="primary" @click="enterHunt(scope.row)">
                      查看
                    </el-button>
                    <el-button size="small" v-if="scope.row.status === 'DRAFT'" @click="activateHunt(scope.row.id)">
                      激活
                    </el-button>
                  </el-button-group>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <el-empty v-else description="还没有创建任何寻宝活动" />
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="showCreateDialog" title="创建AR寻宝捐赠" width="600px">
      <el-form :model="createForm" label-width="120px">
        <el-form-item label="活动名称" required>
          <el-input v-model="createForm.itemName" placeholder="例如：捐赠闲置书籍" />
        </el-form-item>
        <el-form-item label="物品描述">
          <el-input v-model="createForm.itemDescription" type="textarea" :rows="3" placeholder="描述您要捐赠的物品" />
        </el-form-item>
        <el-form-item label="城市">
          <el-select v-model="createForm.city" placeholder="选择城市" style="width: 100%">
            <el-option v-for="city in cities" :key="city.code" :label="city.name" :value="city.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="取件地址">
          <el-input v-model="createForm.pickupAddress" placeholder="详细地址" />
        </el-form-item>
        <el-form-item label="物品图片">
          <el-upload
            action="#"
            :auto-upload="false"
            :on-change="handleImageChange"
            accept="image/*"
          >
            <el-button type="primary">上传图片</el-button>
            <template #tip>
              <div class="el-upload__tip">支持 jpg、png 格式</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="createHunt" :loading="creating">创建活动</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showHuntDetail" :title="currentHunt?.name" width="800px">
      <div v-if="currentHunt" class="hunt-detail">
        <div class="hunt-info-row">
          <div class="info-item">
            <span class="label">状态：</span>
            <el-tag :type="getStatusTagType(currentHunt.status)">{{ getStatusLabel(currentHunt.status) }}</el-tag>
          </div>
          <div class="info-item">
            <span class="label">城市：</span>
            <span>{{ currentHunt.city }}</span>
          </div>
        </div>
        <el-divider />
        <h4>宝藏列表</h4>
        <div v-if="huntTreasures.length > 0" class="treasures-list">
          <div v-for="treasure in huntTreasures" :key="treasure.id" class="treasure-item" :class="{ found: treasure.isFound }">
            <div class="treasure-icon-small" :class="treasure.rarity.toLowerCase()">
              <el-icon :size="24">{{ getTreasureIcon(treasure.treasureType) }}</el-icon>
            </div>
            <div class="treasure-details">
              <div class="treasure-name-row">
                <span class="name">{{ treasure.name }}</span>
                <el-tag v-if="treasure.isFound" type="success" size="small">已发现</el-tag>
                <el-tag v-else type="info" size="small">等待发现</el-tag>
              </div>
              <div class="treasure-meta">
                <span class="rarity" :class="treasure.rarity.toLowerCase()">{{ getRarityLabel(treasure.rarity) }}</span>
                <span class="reward">奖励: {{ treasure.rewardAmount }} 时间币</span>
                <span v-if="treasure.isFound" class="found-by">发现者ID: {{ treasure.foundById }}</span>
              </div>
              <div v-if="treasure.hintText" class="hint">
                <el-icon><InfoFilled /></el-icon>
                提示: {{ treasure.hintText }}
              </div>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无宝藏信息" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { arTreasureApi, crossCityApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Plus, Refresh, Location, Coin, InfoFilled, Present, Medal, Trophy, Key, Star, Sun } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('hunts')
const activeHunts = ref([])
const myFoundTreasures = ref([])
const myCreatedHunts = ref([])
const cities = ref([])

const showCreateDialog = ref(false)
const showHuntDetail = ref(false)
const currentHunt = ref(null)
const huntTreasures = ref([])
const creating = ref(false)

const createForm = ref({
  itemName: '',
  itemDescription: '',
  city: '',
  pickupAddress: '',
  itemImageUrl: ''
})

const statusLabels = {
  DRAFT: '草稿',
  ACTIVE: '进行中',
  PAUSED: '已暂停',
  COMPLETED: '已完成',
  CANCELLED: '已取消'
}

const rarityLabels = {
  COMMON: '普通',
  UNCOMMON: '稀有',
  RARE: '史诗',
  EPIC: '传说',
  LEGENDARY: '神话'
}

const treasureIcons = {
  DONATION_BOX: Present,
  SERVICE_TOKEN: Medal,
  GOLDEN_HEART: Trophy,
  MAGIC_KEY: Key,
  STAR_FRAGMENT: Star,
  RAINBOW_CRYSTAL: Sun
}

const getStatusLabel = (status) => statusLabels[status] || status
const getRarityLabel = (rarity) => rarityLabels[rarity] || rarity

const getTreasureIcon = (type) => {
  return treasureIcons[type] || Present
}

const getStatusTagType = (status) => {
  const types = {
    ACTIVE: 'success',
    COMPLETED: 'success',
    PAUSED: 'warning',
    DRAFT: 'info',
    CANCELLED: 'danger'
  }
  return types[status] || 'info'
}

const calculateProgress = (hunt) => {
  if (!hunt.totalTreasuresCount || hunt.totalTreasuresCount === 0) return 0
  return Math.round(((hunt.treasuresFoundCount || 0) / hunt.totalTreasuresCount) * 100)
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString()
}

onMounted(async () => {
  await Promise.all([
    fetchActiveHunts(),
    fetchCities()
  ])
  if (userStore.isLoggedIn) {
    await Promise.all([
      fetchMyFoundTreasures(),
      fetchMyCreatedHunts()
    ])
  }
})

const fetchCities = async () => {
  try {
    const res = await crossCityApi.getSupportedCities()
    if (res.data.success) {
      cities.value = res.data.data
    }
  } catch (e) {
    console.error('获取城市列表失败:', e)
  }
}

const fetchActiveHunts = async () => {
  try {
    const res = await arTreasureApi.getActiveHunts()
    if (res.data.success) {
      activeHunts.value = res.data.data
    }
  } catch (e) {
    console.error('获取活动列表失败:', e)
  }
}

const fetchMyFoundTreasures = async () => {
  try {
    const res = await arTreasureApi.getMyFoundTreasures()
    if (res.data.success) {
      myFoundTreasures.value = res.data.data
    }
  } catch (e) {
    console.error('获取我的宝藏失败:', e)
  }
}

const fetchMyCreatedHunts = async () => {
  try {
    const res = await arTreasureApi.getMyCreatedHunts()
    if (res.data.success) {
      myCreatedHunts.value = res.data.data
    }
  } catch (e) {
    console.error('获取我创建的活动失败:', e)
  }
}

const enterHunt = async (hunt) => {
  currentHunt.value = hunt
  showHuntDetail.value = true
  
  try {
    const res = await arTreasureApi.getHuntTreasures(hunt.id)
    if (res.data.success) {
      huntTreasures.value = res.data.data
    }
  } catch (e) {
    console.error('获取宝藏列表失败:', e)
  }
}

const activateHunt = async (huntId) => {
  try {
    const res = await arTreasureApi.activateHunt(huntId)
    if (res.data.success) {
      ElMessage.success('活动已激活')
      await fetchActiveHunts()
      await fetchMyCreatedHunts()
    }
  } catch (e) {
    ElMessage.error('激活失败')
  }
}

const handleImageChange = (file) => {
  createForm.value.itemImageUrl = URL.createObjectURL(file.raw)
}

const createHunt = async () => {
  if (!createForm.value.itemName) {
    ElMessage.warning('请输入活动名称')
    return
  }
  
  creating.value = true
  try {
    const res = await arTreasureApi.createDonationHunt({
      city: createForm.value.city || '北京',
      centerLatitude: 39.9042,
      centerLongitude: 116.4074,
      itemName: createForm.value.itemName,
      itemDescription: createForm.value.itemDescription,
      itemImageUrl: createForm.value.itemImageUrl,
      pickupAddress: createForm.value.pickupAddress,
      pickupLatitude: 39.9042,
      pickupLongitude: 116.4074,
      donationType: 'ITEM'
    })
    
    if (res.data.success) {
      ElMessage.success('寻宝活动创建成功！')
      showCreateDialog.value = false
      createForm.value = {
        itemName: '',
        itemDescription: '',
        city: '',
        pickupAddress: '',
        itemImageUrl: ''
      }
      await fetchActiveHunts()
      await fetchMyCreatedHunts()
    }
  } catch (e) {
    ElMessage.error('创建失败')
  } finally {
    creating.value = false
  }
}
</script>

<style scoped>
.ar-treasure-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 10px;
}

.page-header p {
  color: #606266;
}

.login-prompt {
  max-width: 500px;
  margin: 50px auto;
}

.action-bar {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
}

.hunts-list {
  margin-top: 20px;
}

.hunt-card {
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 20px;
}

.hunt-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.hunt-status {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.hunt-status.active {
  background: #67c23a;
  color: #fff;
}

.hunt-status.draft {
  background: #909399;
  color: #fff;
}

.hunt-status.completed {
  background: #409eff;
  color: #fff;
}

.hunt-status.paused {
  background: #e6a23c;
  color: #fff;
}

.hunt-content {
  padding: 10px 0;
}

.hunt-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.hunt-desc {
  color: #606266;
  font-size: 14px;
  margin-bottom: 12px;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.hunt-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
  font-size: 13px;
  color: #909399;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.hunt-progress {
  margin-top: 10px;
}

.progress-text {
  display: block;
  text-align: center;
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.treasures-grid {
  margin-top: 20px;
}

.treasure-card {
  text-align: center;
  margin-bottom: 20px;
}

.treasure-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 15px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.treasure-icon.common {
  background: linear-gradient(135deg, #f0f2f5, #e4e7ed);
  color: #909399;
}

.treasure-icon.uncommon {
  background: linear-gradient(135deg, #67c23a, #95d475);
  color: #fff;
}

.treasure-icon.rare {
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: #fff;
}

.treasure-icon.epic {
  background: linear-gradient(135deg, #909399, #b1b3b8);
  color: #fff;
}

.treasure-icon.legendary {
  background: linear-gradient(135deg, #e6a23c, #f5c780);
  color: #fff;
}

.treasure-info h4 {
  font-size: 16px;
  margin-bottom: 8px;
}

.rarity-tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.rarity-tag.common { background: #f0f2f5; color: #909399; }
.rarity-tag.uncommon { background: #e1f3d8; color: #67c23a; }
.rarity-tag.rare { background: #ecf5ff; color: #409eff; }
.rarity-tag.epic { background: #f4f4f5; color: #909399; }
.rarity-tag.legendary { background: #fdf6ec; color: #e6a23c; }

.reward-text {
  color: #67c23a;
  font-weight: 600;
  margin: 8px 0;
}

.found-time {
  color: #909399;
  font-size: 12px;
}

.treasure-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.hunt-detail {
  padding: 10px 0;
}

.hunt-info-row {
  display: flex;
  gap: 30px;
  margin-bottom: 10px;
}

.info-item .label {
  color: #909399;
}

.treasures-list {
  margin-top: 15px;
}

.treasure-item {
  display: flex;
  gap: 15px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 10px;
  transition: all 0.3s;
}

.treasure-item.found {
  background: #f0f9eb;
  border: 1px solid #67c23a;
}

.treasure-icon-small {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.treasure-icon-small.common { background: #f0f2f5; color: #909399; }
.treasure-icon-small.uncommon { background: #e1f3d8; color: #67c23a; }
.treasure-icon-small.rare { background: #ecf5ff; color: #409eff; }
.treasure-icon-small.epic { background: #f4f4f5; color: #fff; }
.treasure-icon-small.legendary { background: #fdf6ec; color: #e6a23c; }

.treasure-details {
  flex: 1;
}

.treasure-name-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 5px;
}

.treasure-name-row .name {
  font-weight: 600;
}

.treasure-meta {
  display: flex;
  gap: 15px;
  font-size: 13px;
  color: #909399;
}

.treasure-meta .rarity {
  padding: 1px 6px;
  border-radius: 3px;
  font-size: 12px;
}

.treasure-meta .rarity.common { background: #f0f2f5; }
.treasure-meta .rarity.uncommon { background: #e1f3d8; }
.treasure-meta .rarity.rare { background: #ecf5ff; }
.treasure-meta .rarity.epic { background: #f4f4f5; }
.treasure-meta .rarity.legendary { background: #fdf6ec; }

.hint {
  margin-top: 8px;
  font-size: 13px;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 5px;
}
</style>
