import { ref, computed, watch } from 'vue'
import { orderApi } from '@/api'

export const ORDER_STATUSES = {
  PENDING: 'pending',
  ACCEPTED: 'accepted',
  COMPLETED: 'completed',
  CANCELLED: 'cancelled'
}

export const ORDER_TYPES = {
  CONSUMER: 'consumer',
  PROVIDER: 'provider'
}

const STATUS_CONFIG = {
  [ORDER_STATUSES.PENDING]: {
    text: '待确认',
    type: 'warning',
    icon: 'Clock'
  },
  [ORDER_STATUSES.ACCEPTED]: {
    text: '进行中',
    type: 'primary',
    icon: 'Loading'
  },
  [ORDER_STATUSES.COMPLETED]: {
    text: '已完成',
    type: 'success',
    icon: 'CircleCheck'
  },
  [ORDER_STATUSES.CANCELLED]: {
    text: '已取消',
    type: 'info',
    icon: 'Close'
  }
}

export function useOrders() {
  const orderType = ref(ORDER_TYPES.CONSUMER)
  const activeTab = ref('')
  const orders = ref([])
  const loading = ref(false)
  const error = ref(null)

  const statusCounts = computed(() => {
    const counts = {}
    Object.values(ORDER_STATUSES).forEach(status => {
      counts[status] = orders.value.filter(o => o.status === status).length
    })
    return counts
  })

  const pendingCount = computed(() => statusCounts.value[ORDER_STATUSES.PENDING])
  const acceptedCount = computed(() => statusCounts.value[ORDER_STATUSES.ACCEPTED])

  const tabs = computed(() => [
    { name: '', label: '全部', showBadge: false },
    { name: ORDER_STATUSES.PENDING, label: '待确认', showBadge: true, count: pendingCount },
    { name: ORDER_STATUSES.ACCEPTED, label: '进行中', showBadge: true, count: acceptedCount },
    { name: ORDER_STATUSES.COMPLETED, label: '已完成', showBadge: false },
    { name: ORDER_STATUSES.CANCELLED, label: '已取消', showBadge: false }
  ])

  function getStatusConfig(status) {
    return STATUS_CONFIG[status] || { text: status, type: 'info', icon: 'QuestionFilled' }
  }

  function getStatusText(status) {
    return getStatusConfig(status).text
  }

  function getStatusType(status) {
    return getStatusConfig(status).type
  }

  function getStatusIcon(status) {
    return getStatusConfig(status).icon
  }

  function getOrderDisplayInfo(order, type) {
    const isConsumer = type === ORDER_TYPES.CONSUMER
    return {
      counterpartyName: isConsumer ? order.providerName : order.consumerName,
      counterpartyLabel: isConsumer ? '服务者' : '购买者',
      amountLabel: isConsumer ? '支付金额' : '获得收益',
      progressLabel: isConsumer ? '服务进度' : '订单进度'
    }
  }

  function getAvailableActions(order, type) {
    const actions = []
    const isProvider = type === ORDER_TYPES.PROVIDER
    
    if (isProvider && order.status === ORDER_STATUSES.PENDING) {
      actions.push({ key: 'accept', label: '接受订单', type: 'primary' })
    }
    
    if (order.status === ORDER_STATUSES.ACCEPTED) {
      actions.push({ key: 'complete', label: '确认完成', type: 'success' })
    }
    
    if (order.status === ORDER_STATUSES.PENDING || order.status === ORDER_STATUSES.ACCEPTED) {
      actions.push({ key: 'cancel', label: '取消订单', type: 'danger', plain: true })
    }
    
    if (order.status === ORDER_STATUSES.COMPLETED) {
      const isConsumer = type === ORDER_TYPES.CONSUMER
      if (isConsumer && !order.providerRating) {
        actions.push({ key: 'rate_provider', label: '评价服务者', type: 'primary', plain: true })
      }
      if (!isConsumer && !order.consumerRating) {
        actions.push({ key: 'rate_consumer', label: '评价购买者', type: 'primary', plain: true })
      }
    }
    
    return actions
  }

  async function fetchOrders() {
    loading.value = true
    error.value = null
    
    try {
      let res
      if (orderType.value === ORDER_TYPES.CONSUMER) {
        res = await orderApi.getMyConsumerOrders(activeTab.value)
      } else {
        res = await orderApi.getMyProviderOrders(activeTab.value)
      }
      
      if (res.data.success) {
        orders.value = res.data.data
      } else {
        error.value = res.data.message || '获取订单失败'
      }
    } catch (err) {
      error.value = err.message || '网络错误'
      console.error('获取订单列表失败:', err)
    } finally {
      loading.value = false
    }
  }

  watch([orderType, activeTab], () => {
    fetchOrders()
  }, { immediate: false })

  return {
    orderType,
    activeTab,
    orders,
    loading,
    error,
    statusCounts,
    pendingCount,
    acceptedCount,
    tabs,
    fetchOrders,
    getStatusConfig,
    getStatusText,
    getStatusType,
    getStatusIcon,
    getOrderDisplayInfo,
    getAvailableActions,
    ORDER_STATUSES,
    ORDER_TYPES
  }
}
