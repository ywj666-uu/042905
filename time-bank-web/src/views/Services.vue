<template>
  <div class="services-page">
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索服务..."
        prefix-icon="Search"
        style="width: 400px"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>
    
    <category-list @category-change="handleCategoryChange" />
    
    <div class="services-content">
      <div class="section-header">
        <h3>{{ currentCategory ? currentCategory : '全部服务' }}</h3>
        <span class="service-count">共 {{ services.length }} 个服务</span>
      </div>
      
      <el-empty v-if="services.length === 0" description="暂无服务" />
      
      <el-row :gutter="20" v-else>
        <el-col :span="8" v-for="service in services" :key="service.id">
          <service-card :service="service" />
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { serviceApi } from '@/api'
import CategoryList from '@/components/CategoryList.vue'
import ServiceCard from '@/components/ServiceCard.vue'

const route = useRoute()

const searchKeyword = ref('')
const currentCategory = ref('')
const services = ref([])

onMounted(async () => {
  const category = route.query.category
  if (category) {
    currentCategory.value = decodeURIComponent(category)
    await fetchByCategory(currentCategory.value)
  } else {
    await fetchAll()
  }
})

async function fetchAll() {
  try {
    const res = await serviceApi.getRecent()
    if (res.data.success) {
      services.value = res.data.data
    }
  } catch (error) {
    console.error('获取服务列表失败:', error)
  }
}

async function fetchByCategory(category) {
  try {
    const res = await serviceApi.getByCategory(category)
    if (res.data.success) {
      services.value = res.data.data
    }
  } catch (error) {
    console.error('按分类获取服务失败:', error)
  }
}

async function handleSearch() {
  if (!searchKeyword.value.trim()) {
    await fetchAll()
    currentCategory.value = ''
    return
  }
  
  try {
    const res = await serviceApi.search(searchKeyword.value)
    if (res.data.success) {
      services.value = res.data.data
      currentCategory.value = `搜索：${searchKeyword.value}`
    }
  } catch (error) {
    console.error('搜索服务失败:', error)
  }
}

function handleCategoryChange(category) {
  currentCategory.value = category
  if (category) {
    fetchByCategory(category)
  } else {
    fetchAll()
  }
}
</script>

<style scoped>
.services-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.search-bar {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
}

.services-content {
  margin-top: 30px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.service-count {
  color: #909399;
  font-size: 14px;
}
</style>
