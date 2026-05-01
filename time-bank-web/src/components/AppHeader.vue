<template>
  <el-header class="app-header">
    <div class="header-content">
      <router-link to="/" class="logo">
        <el-icon :size="30" color="#409eff"><Clock /></el-icon>
        <span class="logo-text">时间银行</span>
      </router-link>
      
      <el-menu
        :default-active="activeMenu"
        mode="horizontal"
        background-color="transparent"
        text-color="#303133"
        active-text-color="#409eff"
        class="nav-menu"
      >
        <el-menu-item index="/">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/services">
          <el-icon><Service /></el-icon>
          <span>服务广场</span>
        </el-menu-item>
        <el-menu-item index="/future-tasks">
          <el-icon><Timer /></el-icon>
          <span>时间期货</span>
        </el-menu-item>
        <el-menu-item index="/fusion-tasks">
          <el-icon><Share /></el-icon>
          <span>技能融合</span>
        </el-menu-item>
        <el-menu-item index="/dynamic-rates">
          <el-icon><TrendCharts /></el-icon>
          <span>动态汇率</span>
        </el-menu-item>
        <el-menu-item index="/donations">
          <el-icon><Heart /></el-icon>
          <span>爱心接力</span>
        </el-menu-item>
        <el-menu-item index="/ar-treasure">
          <el-icon><VideoCamera /></el-icon>
          <span>AR寻宝</span>
        </el-menu-item>
        <el-menu-item index="/cross-city">
          <el-icon><Connection /></el-icon>
          <span>跨城通兑</span>
        </el-menu-item>
        <el-menu-item index="/rankings">
          <el-icon><Trophy /></el-icon>
          <span>排行榜</span>
        </el-menu-item>
        <el-menu-item v-if="userStore.isLoggedIn" index="/publish-service">
          <el-icon><Plus /></el-icon>
          <span>发布服务</span>
        </el-menu-item>
      </el-menu>
      
      <div class="user-area">
        <template v-if="userStore.isLoggedIn">
          <div class="user-info" @click="showProfile">
            <el-avatar :size="32">
              {{ userStore.userInfo?.nickname?.charAt(0) || userStore.userInfo?.username?.charAt(0) }}
            </el-avatar>
            <span class="user-name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
            <el-icon><ArrowDown /></el-icon>
          </div>
          <el-dropdown @command="handleCommand">
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="my-orders">我的订单</el-dropdown-item>
                <el-dropdown-item command="my-services">我的服务</el-dropdown-item>
                <el-dropdown-item command="transactions">交易记录</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <router-link to="/login" class="login-btn">登录</router-link>
          <router-link to="/register" class="register-btn">注册</router-link>
        </template>
      </div>
    </div>
  </el-header>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

function showProfile() {
  if (userStore.isLoggedIn) {
    router.push('/profile')
  }
}

async function handleCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'my-orders':
      router.push('/my-orders')
      break
    case 'my-services':
      router.push('/my-services')
      break
    case 'transactions':
      router.push('/transactions')
      break
    case 'logout':
        try {
          await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          })
          userStore.logout()
          router.push('/')
        } catch {}
      break
  }
}
</script>

<style scoped>
.app-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  height: 60px !important;
  padding: 0;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  text-decoration: none;
}

.logo-text {
  background: linear-gradient(135deg, #409eff, #67c23a);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.nav-menu {
  border-bottom: none;
}

.nav-menu .el-menu-item {
  height: 60px;
  line-height: 60px;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.user-name {
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.login-btn, .register-btn {
  padding: 8px 20px;
  border-radius: 20px;
  text-decoration: none;
  font-size: 14px;
}

.login-btn {
  color: #409eff;
  border: 1px solid #409eff;
}

.register-btn {
  background: linear-gradient(135deg, #409eff, #67c23a);
  color: #fff;
}
</style>
