<template>
  <div class="category-list">
    <h3 class="title">服务分类</h3>
    <div class="categories">
      <div
        v-for="category in categories"
        :key="category.value"
        class="category-item"
        :class="{ active: selectedCategory === category.value }"
        @click="selectCategory(category.value)"
      >
        <el-icon :size="24">{{ category.icon }}</el-icon>
        <span>{{ category.label }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const emit = defineEmits(['categoryChange'])

const router = useRouter()

const categories = [
  { value: '', label: '全部', icon: 'Grid' },
  { value: '代购跑腿', label: '代购跑腿', icon: 'Van' },
  { value: '陪伴服务', label: '陪伴服务', icon: 'User' },
  { value: '技能教学', label: '技能教学', icon: 'Reading' },
  { value: '日常帮助', label: '日常帮助', icon: 'Tools' },
  { value: '其他服务', label: '其他服务', icon: 'MoreFilled' }
]

const selectedCategory = ref('')

function selectCategory(value) {
  selectedCategory.value = value
  emit('categoryChange', value)
}
</script>

<style scoped>
.category-list {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 15px;
  color: #303133;
}

.categories {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  padding: 12px 20px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  min-width: 80px;
}

.category-item:hover {
  background: #ecf5ff;
  color: #409eff;
}

.category-item.active {
  background: linear-gradient(135deg, #409eff, #67c23a);
  color: #fff;
}

.category-item span {
  font-size: 13px;
}
</style>
