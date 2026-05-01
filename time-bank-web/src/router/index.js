import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { requiresAuth: false, title: '首页' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false, title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { requiresAuth: false, title: '注册' }
  },
  {
    path: '/services',
    name: 'Services',
    component: () => import('@/views/Services.vue'),
    meta: { requiresAuth: false, title: '服务列表' }
  },
  {
    path: '/services/:id',
    name: 'ServiceDetail',
    component: () => import('@/views/ServiceDetail.vue'),
    meta: { requiresAuth: false, title: '服务详情' }
  },
  {
    path: '/publish-service',
    name: 'PublishService',
    component: () => import('@/views/PublishService.vue'),
    meta: { requiresAuth: true, title: '发布服务' }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { requiresAuth: true, title: '个人中心' }
  },
  {
    path: '/my-orders',
    name: 'MyOrders',
    component: () => import('@/views/MyOrders.vue'),
    meta: { requiresAuth: true, title: '我的订单' }
  },
  {
    path: '/my-services',
    name: 'MyServices',
    component: () => import('@/views/MyServices.vue'),
    meta: { requiresAuth: true, title: '我的服务' }
  },
  {
    path: '/transactions',
    name: 'Transactions',
    component: () => import('@/views/Transactions.vue'),
    meta: { requiresAuth: true, title: '交易记录' }
  },
  {
    path: '/rankings',
    name: 'Rankings',
    component: () => import('@/views/Rankings.vue'),
    meta: { requiresAuth: false, title: '排行榜' }
  },
  {
    path: '/future-tasks',
    name: 'FutureTasks',
    component: () => import('@/views/FutureTasks.vue'),
    meta: { requiresAuth: false, title: '时间期货' }
  },
  {
    path: '/future-tasks/:id',
    name: 'FutureTaskDetail',
    component: () => import('@/views/FutureTaskDetail.vue'),
    meta: { requiresAuth: false, title: '时间期货详情' }
  },
  {
    path: '/publish-future',
    name: 'PublishFuture',
    component: () => import('@/views/PublishFuture.vue'),
    meta: { requiresAuth: true, title: '发布时间期货' }
  },
  {
    path: '/fusion-tasks',
    name: 'SkillFusionTasks',
    component: () => import('@/views/SkillFusionTasks.vue'),
    meta: { requiresAuth: false, title: '技能融合' }
  },
  {
    path: '/fusion-tasks/:id',
    name: 'SkillFusionDetail',
    component: () => import('@/views/SkillFusionDetail.vue'),
    meta: { requiresAuth: false, title: '技能融合详情' }
  },
  {
    path: '/publish-fusion',
    name: 'PublishFusion',
    component: () => import('@/views/PublishFusion.vue'),
    meta: { requiresAuth: true, title: '发布技能融合任务' }
  },
  {
    path: '/dynamic-rates',
    name: 'DynamicRates',
    component: () => import('@/views/DynamicRates.vue'),
    meta: { requiresAuth: false, title: '动态时间价值' }
  },
  {
    path: '/ocr-records',
    name: 'OcrRecords',
    component: () => import('@/views/OcrRecords.vue'),
    meta: { requiresAuth: true, title: 'OCR凭证管理' }
  },
  {
    path: '/donations',
    name: 'Donations',
    component: () => import('@/views/Donations.vue'),
    meta: { requiresAuth: false, title: '爱心接力' }
  },
  {
    path: '/donations/:id',
    name: 'DonationDetail',
    component: () => import('@/views/DonationDetail.vue'),
    meta: { requiresAuth: false, title: '捐赠详情' }
  },
  {
    path: '/donate-time',
    name: 'DonateTime',
    component: () => import('@/views/DonateTime.vue'),
    meta: { requiresAuth: true, title: '捐赠时间币' }
  },
  {
    path: '/donate-item',
    name: 'DonateItem',
    component: () => import('@/views/DonateItem.vue'),
    meta: { requiresAuth: true, title: '捐赠物品' }
  },
  {
    path: '/ar-treasure',
    name: 'ARTreasure',
    component: () => import('@/views/ARTreasure.vue'),
    meta: { requiresAuth: false, title: 'AR实景寻宝' }
  },
  {
    path: '/cross-city',
    name: 'CrossCityTransfer',
    component: () => import('@/views/CrossCityTransfer.vue'),
    meta: { requiresAuth: false, title: '跨城时间通兑' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  document.title = to.meta.title ? `${to.meta.title} - 社区互助时间银行` : '社区互助时间银行'
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
  } else if ((to.path === '/login' || to.path === '/register') && userStore.isLoggedIn) {
    next('/')
  } else {
    next()
  }
})

export default router
