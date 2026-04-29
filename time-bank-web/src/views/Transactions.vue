<template>
  <div class="transactions-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>交易记录</h2>
          <el-radio-group v-model="filterType" @change="fetchTransactions">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="income">收入</el-radio-button>
            <el-radio-button value="payment">支出</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <el-empty v-if="transactions.length === 0" description="暂无交易记录" />
      
      <el-timeline v-else>
        <el-timeline-item
          v-for="(transaction, index) in transactions"
          :key="transaction.id"
          :type="transaction.transactionType === 'income' ? 'success' : 'danger'"
          :timestamp="formatDate(transaction.createdAt)"
          placement="top"
        >
          <el-card>
            <div class="transaction-item">
              <div class="transaction-info">
                <h4>{{ transaction.description }}</h4>
                <p class="transaction-type">
                  <el-tag :type="transaction.transactionType === 'income' ? 'success' : 'danger'" size="small">
                    {{ transaction.transactionType === 'income' ? '收入' : '支出' }}
                  </el-tag>
                  <span class="related" v-if="transaction.relatedUserId">
                    相关用户ID: {{ transaction.relatedUserId }}
                  </span>
                </p>
              </div>
              <div class="transaction-amount">
                <span :class="transaction.transactionType === 'income' ? 'income' : 'payment'">
                  {{ transaction.transactionType === 'income' ? '+' : '' }}{{ transaction.timeAmount }}
                </span>
                <span class="unit">小时</span>
              </div>
            </div>
            <div class="balance-info">
              <span>交易前余额: {{ transaction.balanceBefore }} 小时</span>
              <span>交易后余额: {{ transaction.balanceAfter }} 小时</span>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { userApi } from '@/api'

const filterType = ref('')
const transactions = ref([])

onMounted(() => {
  fetchTransactions()
})

async function fetchTransactions() {
  try {
    const res = await userApi.getTransactions(filterType.value)
    if (res.data.success) {
      transactions.value = res.data.data
    }
  } catch (error) {
    console.error('获取交易记录失败:', error)
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}
</script>

<style scoped>
.transactions-page {
  padding: 20px;
  max-width: 800px;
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

.transaction-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.transaction-info h4 {
  margin: 0 0 8px;
  font-size: 16px;
  color: #303133;
}

.transaction-type {
  display: flex;
  align-items: center;
  gap: 10px;
}

.transaction-type .related {
  color: #909399;
  font-size: 13px;
}

.transaction-amount {
  text-align: right;
}

.transaction-amount .income {
  font-size: 20px;
  font-weight: bold;
  color: #67c23a;
}

.transaction-amount .payment {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
}

.transaction-amount .unit {
  margin-left: 5px;
  color: #909399;
  font-size: 14px;
}

.balance-info {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  color: #909399;
  font-size: 13px;
}
</style>
