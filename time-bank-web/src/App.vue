<template>
  <el-config-provider :locale="zhCn">
    <div class="app-container">
      <AppHeader v-if="isLoggedIn" />
      <router-view />
    </div>
  </el-config-provider>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import AppHeader from '@/components/AppHeader.vue'

const route = useRoute()
const userStore = useUserStore()

const isLoggedIn = computed(() => {
  return userStore.isLoggedIn && route.meta.requiresAuth !== false
})
</script>

<style>
.app-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}
</style>
