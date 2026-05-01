<template>
  <div class="cross-city-page">
    <div class="page-header">
      <h1>跨城时间通兑</h1>
      <p>基于区块链的跨城市时间币转账与结算系统</p>
    </div>

    <el-tabs v-model="activeTab" class="main-tabs">
      <el-tab-pane label="转账中心" name="transfer">
        <el-row :gutter="24">
          <el-col :xs="24" :md="12">
            <el-card class="transfer-card">
              <template #header>
                <div class="card-header">
                  <span>发起跨城转账</span>
                  <el-tag type="info">模拟模式</el-tag>
                </div>
              </template>
              <el-form :model="transferForm" label-width="100px">
                <el-form-item label="转出城市">
                  <el-select v-model="transferForm.fromCity" placeholder="选择转出城市" style="width: 100%" @change="updateExchangeRate">
                    <el-option v-for="city in cities" :key="city.code" :label="city.name" :value="city.name" />
                  </el-select>
                </el-form-item>
                <el-form-item label="转入城市">
                  <el-select v-model="transferForm.toCity" placeholder="选择转入城市" style="width: 100%" @change="updateExchangeRate">
                    <el-option v-for="city in cities" :key="city.code" :label="city.name" :value="city.name" />
                  </el-select>
                </el-form-item>
                <el-form-item label="转账金额">
                  <el-input-number v-model="transferForm.amount" :min="1" :max="100000" :precision="1" style="width: 100%" />
                  <div class="balance-info">
                    当前余额: <span class="highlight">{{ userStore.userInfo?.timeBalance || 0 }}</span> 时间币
                  </div>
                </el-form-item>
                <el-form-item v-if="exchangeRate" label="汇率">
                  <div class="exchange-rate-info">
                    1 {{ transferForm.fromCity }}时间币 = <span class="highlight">{{ exchangeRate }}</span> {{ transferForm.toCity }}时间币
                  </div>
                </el-form-item>
                <el-form-item label="收款方ID">
                  <el-input v-model="transferForm.toUserId" placeholder="用户ID（可选，不填则转入您的其他城市钱包）" />
                </el-form-item>
                <el-form-item label="转账类型">
                  <el-select v-model="transferForm.transferType" style="width: 100%">
                    <el-option label="时间币转账" value="TIME_COIN_TRANSFER" />
                    <el-option label="捐赠转账" value="DONATION_TRANSFER" />
                    <el-option label="服务支付" value="SERVICE_PAYMENT" />
                  </el-select>
                </el-form-item>
                <el-form-item label="备注">
                  <el-input v-model="transferForm.description" type="textarea" :rows="2" placeholder="转账备注（可选）" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="initiateTransfer" :loading="transferring" style="width: 100%">
                    确认转账
                  </el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>

          <el-col :xs="24" :md="12">
            <el-card class="info-card">
              <template #header>
                <span>汇率一览</span>
              </template>
              <el-table :data="exchangeRateList" style="width: 100%" size="small">
                <el-table-column prop="from" label="转出城市" />
                <el-table-column prop="to" label="转入城市" />
                <el-table-column prop="rate" label="汇率">
                  <template #default="scope">
                    <span class="rate-value">{{ scope.row.rate }}</span>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>

            <el-card class="info-card mt-20">
              <template #header>
                <span>支持的城市</span>
              </template>
              <div class="city-list">
                <el-tag v-for="city in cities" :key="city.code" class="city-tag">
                  {{ city.name }}
                </el-tag>
              </div>
            </el-card>

            <el-card class="info-card mt-20">
              <template #header>
                <div class="card-header">
                  <span>区块链状态</span>
                  <el-tag v-if="blockchainInfo?.isSimulated" type="warning">模拟链</el-tag>
                </div>
              </template>
              <div class="blockchain-info" v-if="blockchainInfo">
                <div class="info-row">
                  <span class="label">链ID:</span>
                  <span class="value">{{ blockchainInfo.chainId }}</span>
                </div>
                <div class="info-row">
                  <span class="label">区块高度:</span>
                  <span class="value">{{ blockchainInfo.blockHeight || 0 }}</span>
                </div>
                <div class="info-row">
                  <span class="label">共识机制:</span>
                  <span class="value">{{ blockchainInfo.consensusType }}</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <el-tab-pane label="转账记录" name="history">
        <div class="action-bar">
          <el-select v-model="filterStatus" placeholder="状态筛选" clearable style="width: 150px" @change="fetchMyTransfers">
            <el-option label="待处理" value="PENDING" />
            <el-option label="处理中" value="INITIATED" />
            <el-option label="确认中" value="CONFIRMING" />
            <el-option label="结算中" value="SETTLING" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="失败" value="FAILED" />
          </el-select>
          <el-button @click="fetchMyTransfers">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>

        <el-table :data="myTransfers" style="width: 100%" v-loading="loadingTransfers">
          <el-table-column prop="transferId" label="交易ID" width="250">
            <template #default="scope">
              <span class="tx-id">{{ scope.row.transferId }}</span>
            </template>
          </el-table-column>
          <el-table-column label="转账路径" width="200">
            <template #default="scope">
              <div class="transfer-path">
                <span class="city">{{ scope.row.fromCity }}</span>
                <el-icon><ArrowRight /></el-icon>
                <span class="city">{{ scope.row.toCity }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" width="120">
            <template #default="scope">
              <span class="amount">{{ scope.row.amount }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="exchangeRate" label="汇率" width="100">
            <template #default="scope">
              {{ scope.row.exchangeRate }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="120">
            <template #default="scope">
              <el-tag :type="getStatusTagType(scope.row.status)" size="small">
                {{ getStatusLabel(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="initiatedAt" label="发起时间" width="180">
            <template #default="scope">
              {{ formatTime(scope.row.initiatedAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="scope">
              <el-button link type="primary" @click="viewTransferDetail(scope.row)">
                详情
              </el-button>
              <el-button 
                v-if="['PENDING', 'INITIATED'].includes(scope.row.status)" 
                link type="danger" 
                @click="cancelTransfer(scope.row.transferId)"
              >
                取消
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="myTransfers.length === 0 && !loadingTransfers" description="暂无转账记录" />
      </el-tab-pane>

      <el-tab-pane label="区块链探索" name="blockchain">
        <el-row :gutter="24">
          <el-col :xs="24" :md="12">
            <el-card>
              <template #header>
                <div class="card-header">
                  <span>最新区块</span>
                  <el-button type="primary" size="small" @click="manualMine">手动挖矿</el-button>
                </div>
              </template>
              <div class="blocks-list">
                <div v-for="block in recentBlocks" :key="block.blockNumber" class="block-item" @click="viewBlockDetail(block)">
                  <div class="block-header">
                    <span class="block-number">#{{ block.blockNumber }}</span>
                    <el-tag type="success" size="small">{{ block.status }}</el-tag>
                  </div>
                  <div class="block-info">
                    <div class="info-item">
                      <span class="label">哈希:</span>
                      <span class="hash-text">{{ block.blockHash?.substring(0, 20) }}...</span>
                    </div>
                    <div class="info-item">
                      <span class="label">交易数:</span>
                      <span>{{ block.transactionCount || 0 }}</span>
                    </div>
                    <div class="info-item">
                      <span class="label">时间:</span>
                      <span>{{ formatTime(block.blockTimestamp) }}</span>
                    </div>
                    <div v-if="block.fromCity || block.toCity" class="info-item">
                      <span class="label">跨城:</span>
                      <span>{{ block.fromCity }} → {{ block.toCity }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>

          <el-col :xs="24" :md="12">
            <el-card>
              <template #header>
                <span>区块链统计</span>
              </template>
              <div class="stats-grid">
                <div class="stat-box">
                  <div class="stat-value">{{ blockchainStats?.blockHeight || 0 }}</div>
                  <div class="stat-label">区块高度</div>
                </div>
                <div class="stat-box">
                  <div class="stat-value">{{ blockchainStats?.blockCount || 0 }}</div>
                  <div class="stat-label">区块总数</div>
                </div>
                <div class="stat-box">
                  <div class="stat-value">{{ blockchainStats?.totalAmountTransacted || 0 }}</div>
                  <div class="stat-label">总交易量</div>
                </div>
                <div class="stat-box">
                  <div class="stat-value">{{ blockchainStats?.pendingTransactions || 0 }}</div>
                  <div class="stat-label">待处理交易</div>
                </div>
              </div>
            </el-card>

            <el-card class="mt-20">
              <template #header>
                <span>协议信息</span>
              </template>
              <div class="protocol-info">
                <div class="info-row">
                  <span class="label">协议名称:</span>
                  <span class="value">跨城时间通兑协议</span>
                </div>
                <div class="info-row">
                  <span class="label">版本:</span>
                  <span class="value">1.0.0</span>
                </div>
                <div class="info-row">
                  <span class="label">出块时间:</span>
                  <span class="value">5秒</span>
                </div>
                <div class="info-row">
                  <span class="label">最大区块大小:</span>
                  <span class="value">100交易/区块</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showTransferDetail" title="转账详情" width="600px">
      <div v-if="selectedTransfer" class="transfer-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="交易ID">{{ selectedTransfer.transferId }}</el-descriptions-item>
          <el-descriptions-item label="转账路径">{{ selectedTransfer.fromCity }} → {{ selectedTransfer.toCity }}</el-descriptions-item>
          <el-descriptions-item label="转账金额">{{ selectedTransfer.amount }} 时间币</el-descriptions-item>
          <el-descriptions-item label="汇率">{{ selectedTransfer.exchangeRate }}</el-descriptions-item>
          <el-descriptions-item label="手续费">{{ selectedTransfer.feeAmount || 0 }} 时间币</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(selectedTransfer.status)">{{ getStatusLabel(selectedTransfer.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="区块链交易哈希">
            <span class="hash-text">{{ selectedTransfer.blockchainTransactionHash || 'N/A' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="数字人民币交易ID">
            <span class="hash-text">{{ selectedTransfer.digitalCnyTransactionId || 'N/A' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="发起时间">{{ formatTime(selectedTransfer.initiatedAt) }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ formatTime(selectedTransfer.completedAt) || 'N/A' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <el-dialog v-model="showBlockDetail" :title="`区块 #${selectedBlock?.blockNumber}`" width="700px">
      <div v-if="selectedBlock" class="block-detail">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="区块号">{{ selectedBlock.blockNumber }}</el-descriptions-item>
          <el-descriptions-item label="区块哈希">
            <span class="hash-text">{{ selectedBlock.blockHash }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="前一区块哈希">
            <span class="hash-text">{{ selectedBlock.previousBlockHash }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="默克尔根">
            <span class="hash-text">{{ selectedBlock.merkleRoot }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="交易数量">{{ selectedBlock.transactionCount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="难度">{{ selectedBlock.difficulty }}</el-descriptions-item>
          <el-descriptions-item label="Nonce">{{ selectedBlock.nonce }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ selectedBlock.status }}</el-descriptions-item>
          <el-descriptions-item label="共识类型">{{ selectedBlock.consensusType }}</el-descriptions-item>
          <el-descriptions-item label="跨城信息">
            {{ selectedBlock.fromCity || 'N/A' }} → {{ selectedBlock.toCity || 'N/A' }}
          </el-descriptions-item>
          <el-descriptions-item label="总金额">{{ selectedBlock.totalAmount || 0 }} 时间币</el-descriptions-item>
          <el-descriptions-item label="总手续费">{{ selectedBlock.totalFees || 0 }} 时间币</el-descriptions-item>
          <el-descriptions-item label="出块时间">{{ formatTime(selectedBlock.blockTimestamp) }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { crossCityApi, blockchainApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, ArrowRight } from '@element-plus/icons-vue'

const userStore = useUserStore()

const activeTab = ref('transfer')
const cities = ref([])
const exchangeRates = ref({})
const exchangeRate = ref(null)
const exchangeRateList = ref([])
const myTransfers = ref([])
const recentBlocks = ref([])
const blockchainInfo = ref({})
const blockchainStats = ref({})

const transferForm = ref({
  fromCity: '',
  toCity: '',
  amount: 10,
  toUserId: '',
  transferType: 'TIME_COIN_TRANSFER',
  description: ''
})

const filterStatus = ref('')
const transferring = ref(false)
const loadingTransfers = ref(false)

const showTransferDetail = ref(false)
const showBlockDetail = ref(false)
const selectedTransfer = ref(null)
const selectedBlock = ref(null)

const statusLabels = {
  PENDING: '待处理',
  INITIATED: '已发起',
  CONFIRMING: '确认中',
  CONFIRMED: '已确认',
  SETTLING: '结算中',
  SETTLED: '已结算',
  COMPLETED: '已完成',
  FAILED: '失败',
  CANCELLED: '已取消'
}

const getStatusLabel = (status) => statusLabels[status] || status

const getStatusTagType = (status) => {
  const types = {
    COMPLETED: 'success',
    CONFIRMED: 'success',
    SETTLED: 'success',
    PENDING: 'info',
    INITIATED: 'warning',
    CONFIRMING: 'warning',
    SETTLING: 'warning',
    FAILED: 'danger',
    CANCELLED: 'info'
  }
  return types[status] || 'info'
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString()
}

onMounted(async () => {
  await Promise.all([
    fetchCities(),
    fetchExchangeRates(),
    fetchBlockchainInfo()
  ])
  if (userStore.isLoggedIn) {
    await fetchMyTransfers()
  }
  await fetchRecentBlocks()
  await fetchBlockchainStats()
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

const fetchExchangeRates = async () => {
  try {
    const res = await crossCityApi.getExchangeRates()
    if (res.data.success) {
      exchangeRates.value = res.data.data
      exchangeRateList.value = Object.entries(res.data.data).map(([key, value]) => {
        const [from, to] = key.split('-')
        return { from, to, rate: value }
      }).slice(0, 10)
    }
  } catch (e) {
    console.error('获取汇率失败:', e)
  }
}

const updateExchangeRate = async () => {
  if (transferForm.value.fromCity && transferForm.value.toCity && transferForm.value.fromCity !== transferForm.value.toCity) {
    try {
      const res = await crossCityApi.getExchangeRate(transferForm.value.fromCity, transferForm.value.toCity)
      if (res.data.success) {
        exchangeRate.value = res.data.data.exchangeRate
      }
    } catch (e) {
      exchangeRate.value = null
    }
  } else {
    exchangeRate.value = null
  }
}

const fetchBlockchainInfo = async () => {
  try {
    const res = await blockchainApi.getInfo()
    if (res.data.success) {
      blockchainInfo.value = res.data.data
    }
  } catch (e) {
    console.error('获取区块链信息失败:', e)
  }
}

const fetchBlockchainStats = async () => {
  try {
    const res = await blockchainApi.getDetailedStats()
    if (res.data.success) {
      blockchainStats.value = res.data.data
    }
  } catch (e) {
    console.error('获取区块链统计失败:', e)
  }
}

const fetchRecentBlocks = async () => {
  try {
    const res = await blockchainApi.getRecentBlocks(10)
    if (res.data.success) {
      recentBlocks.value = res.data.data
    }
  } catch (e) {
    console.error('获取最新区块失败:', e)
  }
}

const fetchMyTransfers = async () => {
  if (!userStore.isLoggedIn) return
  loadingTransfers.value = true
  try {
    const res = await crossCityApi.getMyTransfers(filterStatus.value)
    if (res.data.success) {
      myTransfers.value = res.data.data
    }
  } catch (e) {
    console.error('获取转账记录失败:', e)
  } finally {
    loadingTransfers.value = false
  }
}

const initiateTransfer = async () => {
  if (!transferForm.value.fromCity || !transferForm.value.toCity) {
    ElMessage.warning('请选择转出和转入城市')
    return
  }
  if (transferForm.value.fromCity === transferForm.value.toCity) {
    ElMessage.warning('跨城转账需要选择不同城市')
    return
  }
  if (!transferForm.value.amount || transferForm.value.amount <= 0) {
    ElMessage.warning('请输入有效金额')
    return
  }
  
  transferring.value = true
  try {
    const res = await crossCityApi.initiateTransfer({
      fromCity: transferForm.value.fromCity,
      toCity: transferForm.value.toCity,
      amount: transferForm.value.amount,
      transferType: transferForm.value.transferType,
      toUserId: transferForm.value.toUserId ? parseInt(transferForm.value.toUserId) : null,
      description: transferForm.value.description
    })
    
    if (res.data.success) {
      ElMessage.success('转账已发起，正在处理中...')
      activeTab.value = 'history'
      await fetchMyTransfers()
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '转账失败')
  } finally {
    transferring.value = false
  }
}

const cancelTransfer = async (transferId) => {
  try {
    await ElMessageBox.confirm('确定要取消这笔转账吗？', '确认取消', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await crossCityApi.cancelTransfer(transferId)
    if (res.data.success) {
      ElMessage.success('转账已取消')
      await fetchMyTransfers()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

const viewTransferDetail = (transfer) => {
  selectedTransfer.value = transfer
  showTransferDetail.value = true
}

const viewBlockDetail = (block) => {
  selectedBlock.value = block
  showBlockDetail.value = true
}

const manualMine = async () => {
  try {
    const res = await blockchainApi.manualMine()
    if (res.data.success) {
      ElMessage.success('挖矿成功')
      await fetchRecentBlocks()
      await fetchBlockchainStats()
      await fetchBlockchainInfo()
    }
  } catch (e) {
    ElMessage.error('挖矿失败')
  }
}
</script>

<style scoped>
.cross-city-page {
  max-width: 1400px;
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

.main-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.transfer-card, .info-card {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.balance-info {
  margin-top: 8px;
  font-size: 13px;
  color: #909399;
}

.highlight {
  color: #409eff;
  font-weight: 600;
}

.exchange-rate-info {
  padding: 10px 15px;
  background: #ecf5ff;
  border-radius: 4px;
  font-size: 14px;
}

.rate-value {
  color: #409eff;
  font-weight: 600;
}

.city-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.city-tag {
  cursor: pointer;
}

.mt-20 {
  margin-top: 20px;
}

.action-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.tx-id {
  font-family: 'Monaco', monospace;
  font-size: 12px;
  color: #409eff;
}

.transfer-path {
  display: flex;
  align-items: center;
  gap: 8px;
}

.transfer-path .city {
  font-weight: 500;
}

.amount {
  font-weight: 600;
  color: #e6a23c;
}

.blocks-list {
  max-height: 500px;
  overflow-y: auto;
}

.block-item {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid transparent;
}

.block-item:hover {
  background: #ecf5ff;
  border-color: #409eff;
}

.block-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.block-number {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.hash-text {
  font-family: 'Monaco', monospace;
  font-size: 12px;
  color: #909399;
  word-break: break-all;
}

.info-item {
  display: flex;
  gap: 8px;
  font-size: 13px;
  margin-bottom: 5px;
}

.info-item .label {
  color: #909399;
  flex-shrink: 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.stat-box {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.protocol-info .info-row, .blockchain-info .info-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.protocol-info .info-row:last-child, .blockchain-info .info-row:last-child {
  border-bottom: none;
}

.protocol-info .label, .blockchain-info .label {
  color: #909399;
}

.protocol-info .value, .blockchain-info .value {
  font-weight: 500;
}
</style>
