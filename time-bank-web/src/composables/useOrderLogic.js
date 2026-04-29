import { computed } from 'vue'
import { ShoppingCart, Sell } from '@element-plus/icons-vue'

export const ORDER_TYPES = {
  CONSUMER: 'consumer',
  PROVIDER: 'provider'
}

export const ORDER_STATUSES = {
  PENDING: 'pending',
  ACCEPTED: 'accepted',
  COMPLETED: 'completed',
  CANCELLED: 'cancelled'
}

export function useOrderLogic(order, orderType) {
  const isConsumer = computed(() => orderType.value === ORDER_TYPES.CONSUMER)
  const isProvider = computed(() => orderType.value === ORDER_TYPES.PROVIDER)

  const headerConfig = computed(() => ({
    icon: isConsumer.value ? ShoppingCart : Sell,
    iconColor: isConsumer.value ? '#409eff' : '#67c23a',
    title: isConsumer.value ? '我购买的服务' : '我提供的服务'
  }))

  const headerIcon = computed(() => headerConfig.value.icon)
  const headerIconColor = computed(() => headerConfig.value.iconColor)
  const headerTitle = computed(() => headerConfig.value.title)

  const counterpartyInfo = computed(() => {
    if (isConsumer.value) {
      return {
        name: order.value?.providerName,
        label: '服务者'
      }
    }
    return {
      name: order.value?.consumerName,
      label: '购买者'
    }
  })

  const counterpartyName = computed(() => counterpartyInfo.value.name)
  const counterpartyLabel = computed(() => counterpartyInfo.value.label)

  const amountConfig = computed(() => {
    if (isConsumer.value) {
      return {
        label: '支付金额',
        class: 'amount-negative',
        hint: '完成后支付',
        hintIcon: 'Warning',
        hintColor: '#f56c6c'
      }
    }
    return {
      label: '获得收益',
      class: 'amount-positive',
      hint: '完成后获得',
      hintIcon: 'CircleCheck',
      hintColor: '#67c23a'
    }
  })

  const amountLabel = computed(() => amountConfig.value.label)
  const amountClass = computed(() => amountConfig.value.class)
  const amountHint = computed(() => amountConfig.value.hint)
  const amountHintIcon = computed(() => amountConfig.value.hintIcon)
  const amountHintColor = computed(() => amountConfig.value.hintColor)

  const progressInfo = computed(() => {
    const status = order.value?.status
    let percentage = 0
    let statusType = 'exception'

    switch (status) {
      case ORDER_STATUSES.ACCEPTED:
        percentage = 50
        statusType = ''
        break
      case ORDER_STATUSES.COMPLETED:
        percentage = 100
        statusType = 'success'
        break
      default:
        percentage = 0
        statusType = 'exception'
    }

    return { percentage, statusType, showProgress: status === ORDER_STATUSES.ACCEPTED }
  })

  const progressPercentage = computed(() => progressInfo.value.percentage)
  const progressStatus = computed(() => progressInfo.value.statusType)
  const showProgress = computed(() => progressInfo.value.showProgress)

  const ratingInfo = computed(() => {
    const orderData = order.value
    if (!orderData) {
      return { hasRating: false }
    }

    if (isConsumer.value && orderData.providerRating !== null) {
      return {
        hasRating: true,
        rating: orderData.providerRating,
        comment: orderData.providerComment,
        label: '我的评价'
      }
    }

    if (isProvider.value && orderData.consumerRating !== null) {
      return {
        hasRating: true,
        rating: orderData.consumerRating,
        comment: orderData.consumerComment,
        label: '购买者评价'
      }
    }

    return { hasRating: false }
  })

  const hasRating = computed(() => ratingInfo.value.hasRating)
  const ratingValue = computed(() => ratingInfo.value.rating)
  const ratingComment = computed(() => ratingInfo.value.comment)
  const ratingLabel = computed(() => ratingInfo.value.label)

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

  function formatDateShort(dateStr) {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit'
    })
  }

  function formatTimeShort(dateStr) {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    return date.toLocaleTimeString('zh-CN', {
      hour: '2-digit',
      minute: '2-digit'
    })
  }

  return {
    isConsumer,
    isProvider,
    headerIcon,
    headerIconColor,
    headerTitle,
    counterpartyName,
    counterpartyLabel,
    amountLabel,
    amountClass,
    amountHint,
    amountHintIcon,
    amountHintColor,
    progressPercentage,
    progressStatus,
    showProgress,
    hasRating,
    ratingValue,
    ratingComment,
    ratingLabel,
    formatDate,
    formatDateShort,
    formatTimeShort,
    ORDER_TYPES,
    ORDER_STATUSES
  }
}

export function useOrderAmount(amount, isIncome = false) {
  const amountFormatted = computed(() => {
    return Number(amount.value).toFixed(1)
  })

  const amountColor = computed(() => {
    return isIncome ? '#67c23a' : '#f56c6c'
  })

  const amountPrefix = computed(() => {
    return isIncome ? '+' : ''
  })

  return {
    amountFormatted,
    amountColor,
    amountPrefix
  }
}
