import { ref, computed } from 'vue'
import { orderApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

export const RATING_TYPES = {
  PROVIDER: 'provider',
  CONSUMER: 'consumer'
}

export function useRating(onRatingSuccess) {
  const ratingDialogVisible = ref(false)
  const ratingLoading = ref(false)
  const currentOrder = ref(null)
  const ratingType = ref('')

  const ratingForm = ref({
    rating: 5,
    comment: ''
  })

  const ratingTitle = computed(() => {
    return ratingType.value === RATING_TYPES.PROVIDER ? '评价服务者' : '评价购买者'
  })

  function openRatingDialog(order, type) {
    currentOrder.value = order
    ratingType.value = type
    ratingForm.value = { rating: 5, comment: '' }
    ratingDialogVisible.value = true
  }

  function closeRatingDialog() {
    ratingDialogVisible.value = false
    currentOrder.value = null
    ratingType.value = ''
  }

  async function submitRating() {
    if (!ratingForm.value.rating) {
      ElMessage.warning('请选择评分')
      return
    }
    
    ratingLoading.value = true
    try {
      let res
      if (ratingType.value === RATING_TYPES.PROVIDER) {
        res = await orderApi.rateProvider(currentOrder.value.id, {
          rating: ratingForm.value.rating,
          comment: ratingForm.value.comment
        })
      } else {
        res = await orderApi.rateConsumer(currentOrder.value.id, {
          rating: ratingForm.value.rating,
          comment: ratingForm.value.comment
        })
      }
      
      if (res.data.success) {
        ElMessage.success('评价成功')
        closeRatingDialog()
        if (onRatingSuccess && typeof onRatingSuccess === 'function') {
          onRatingSuccess()
        }
      }
    } catch (error) {
      console.error('评价失败:', error)
      ElMessage.error('评价失败，请稍后重试')
    } finally {
      ratingLoading.value = false
    }
  }

  return {
    ratingDialogVisible,
    ratingLoading,
    currentOrder,
    ratingType,
    ratingForm,
    ratingTitle,
    openRatingDialog,
    closeRatingDialog,
    submitRating,
    RATING_TYPES
  }
}

export function useOrderActions(onSuccess) {
  async function handleAccept(orderId) {
    try {
      await ElMessageBox.confirm('确定接受该订单吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      
      const res = await orderApi.accept(orderId)
      if (res.data.success) {
        ElMessage.success('已接受订单')
        if (onSuccess && typeof onSuccess === 'function') {
          onSuccess()
        }
      }
    } catch (err) {
      if (err !== 'cancel') {
        console.error('接受订单失败:', err)
      }
    }
  }

  async function handleComplete(orderId) {
    try {
      await ElMessageBox.confirm('确认订单已完成？确认后时间币将自动转账。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      
      const res = await orderApi.complete(orderId)
      if (res.data.success) {
        ElMessage.success('订单已完成，时间币已转账')
        if (onSuccess && typeof onSuccess === 'function') {
          onSuccess()
        }
      }
    } catch (err) {
      if (err !== 'cancel') {
        console.error('完成订单失败:', err)
      }
    }
  }

  async function handleCancel(orderId) {
    try {
      await ElMessageBox.confirm('确定取消该订单吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      
      const res = await orderApi.cancel(orderId)
      if (res.data.success) {
        ElMessage.success('订单已取消')
        if (onSuccess && typeof onSuccess === 'function') {
          onSuccess()
        }
      }
    } catch (err) {
      if (err !== 'cancel') {
        console.error('取消订单失败:', err)
      }
    }
  }

  return {
    handleAccept,
    handleComplete,
    handleCancel
  }
}
