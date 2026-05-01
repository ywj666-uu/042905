<template>
  <Teleport to="body">
    <Transition name="donation-modal">
      <div v-if="visible" class="donation-success-overlay" @click="handleOverlayClick">
        <div class="donation-success-modal" @click.stop>
          <div class="animation-container">
            <div class="heart-container">
              <div class="heart-ring" :class="{ 'animate-in': isAnimating }"></div>
              <div class="heart-main" :class="{ 'animate-in': isAnimating }">
                <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" fill="currentColor" />
                </svg>
              </div>
              <div class="sparkles" v-if="isAnimating">
                <span v-for="i in 8" :key="i" class="sparkle" :style="getSparkleStyle(i)">
                  ✦
                </span>
              </div>
            </div>
            
            <div class="checkmark" :class="{ 'animate-in': showCheckmark }">
              <svg class="checkmark-svg" viewBox="0 0 52 52">
                <circle class="checkmark-circle" cx="26" cy="26" r="25" fill="none" />
                <path class="checkmark-check" fill="none" d="M14 27l7 7 16-16" />
              </svg>
            </div>
          </div>
          
          <div class="content-container" :class="{ 'animate-in': showContent }">
            <h2 class="success-title">捐赠成功！</h2>
            <p class="success-message">感谢您的爱心，您的善举将温暖更多人</p>
            
            <div class="donation-details" :class="{ 'animate-in': showDetails }">
              <div class="detail-row">
                <span class="detail-label">捐赠金额</span>
                <span class="detail-value highlight">{{ donationInfo.amount }} <span class="unit">时间币</span></span>
              </div>
              <div class="detail-row">
                <span class="detail-label">受助对象</span>
                <span class="detail-value">{{ donationInfo.beneficiary }}</span>
              </div>
              <div class="detail-row" v-if="donationInfo.message">
                <span class="detail-label">您的寄语</span>
                <span class="detail-value message">"{{ donationInfo.message }}"</span>
              </div>
            </div>
            
            <div class="achievement-badge" :class="{ 'animate-in': showBadge }">
              <div class="badge-icon">
                <el-icon :size="32"><Trophy /></el-icon>
              </div>
              <div class="badge-content">
                <span class="badge-title">爱心天使</span>
                <span class="badge-desc">您已累计捐赠 {{ totalDonated || donationInfo.amount }} 时间币</span>
              </div>
            </div>
            
            <div class="ranking-highlight" v-if="showRanking && rankingInfo" :class="{ 'animate-in': showRanking }">
              <div class="ranking-header">
                <el-icon color="#e6a23c"><TrendCharts /></el-icon>
                <span>爱心榜更新</span>
              </div>
              <div class="ranking-content">
                <div class="ranking-item current-user">
                  <div class="rank-badge" :class="getRankClass(rankingInfo.currentRank)">
                    {{ rankingInfo.currentRank }}
                  </div>
                  <div class="user-info">
                    <el-avatar :size="32">
                      {{ rankingInfo.userName?.charAt(0) || '用' }}
                    </el-avatar>
                    <span class="user-name">{{ rankingInfo.userName }}</span>
                  </div>
                  <div class="amount">
                    {{ rankingInfo.totalAmount }} 时间币
                    <span v-if="rankingInfo.rankUp > 0" class="rank-up">
                      ↑ {{ rankingInfo.rankUp }} 位
                    </span>
                  </div>
                </div>
              </div>
            </div>
            
            <div class="action-buttons" :class="{ 'animate-in': showButtons }">
              <el-button size="large" plain @click="handleViewList">
                查看爱心榜
              </el-button>
              <el-button type="primary" size="large" @click="handleClose">
                继续传递爱心
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { ref, watch, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Trophy, TrendCharts } from '@element-plus/icons-vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  donationInfo: {
    type: Object,
    default: () => ({
      amount: 0,
      beneficiary: '',
      message: '',
      totalDonated: 0
    })
  },
  rankingInfo: {
    type: Object,
    default: null
  },
  showRanking: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['close', 'update:visible'])

const router = useRouter()

const isAnimating = ref(false)
const showCheckmark = ref(false)
const showContent = ref(false)
const showDetails = ref(false)
const showBadge = ref(false)
const showRanking = ref(false)
const showButtons = ref(false)

const totalDonated = ref(props.donationInfo?.totalDonated || props.donationInfo?.amount || 0)

let animationTimer = null

function resetAnimations() {
  isAnimating.value = false
  showCheckmark.value = false
  showContent.value = false
  showDetails.value = false
  showBadge.value = false
  showRanking.value = false
  showButtons.value = false
}

function startAnimations() {
  resetAnimations()
  
  isAnimating.value = true
  
  setTimeout(() => {
    showCheckmark.value = true
  }, 500)
  
  setTimeout(() => {
    showContent.value = true
  }, 800)
  
  setTimeout(() => {
    showDetails.value = true
  }, 1100)
  
  setTimeout(() => {
    showBadge.value = true
  }, 1400)
  
  setTimeout(() => {
    if (props.showRanking && props.rankingInfo) {
      showRanking.value = true
    }
  }, 1700)
  
  setTimeout(() => {
    showButtons.value = true
  }, 2000)
}

watch(() => props.visible, (newVal) => {
  if (newVal) {
    animationTimer = setTimeout(() => {
      startAnimations()
    }, 100)
  } else {
    if (animationTimer) {
      clearTimeout(animationTimer)
    }
    resetAnimations()
  }
})

function getSparkleStyle(index) {
  const angle = (index - 1) * 45
  const distance = 60 + Math.random() * 20
  return {
    '--angle': `${angle}deg`,
    '--distance': `${distance}px`,
    animationDelay: `${index * 0.1}s`
  }
}

function getRankClass(rank) {
  if (rank === 1) return 'gold'
  if (rank === 2) return 'silver'
  if (rank === 3) return 'bronze'
  return ''
}

function handleOverlayClick() {
}

function handleClose() {
  emit('update:visible', false)
  emit('close')
}

function handleViewList() {
  emit('update:visible', false)
  emit('close')
  router.push('/donations#ranking')
}

onUnmounted(() => {
  if (animationTimer) {
    clearTimeout(animationTimer)
  }
})
</script>

<style scoped>
.donation-modal-enter-active,
.donation-modal-leave-active {
  transition: opacity 0.3s ease;
}

.donation-modal-enter-from,
.donation-modal-leave-to {
  opacity: 0;
}

.donation-modal-enter-active .donation-success-modal,
.donation-modal-leave-active .donation-success-modal {
  transition: transform 0.3s ease, opacity 0.3s ease;
}

.donation-modal-enter-from .donation-success-modal,
.donation-modal-leave-to .donation-success-modal {
  transform: scale(0.9) translateY(20px);
  opacity: 0;
}

.donation-success-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  padding: 20px;
}

.donation-success-modal {
  background: linear-gradient(180deg, #fff5f5 0%, #ffffff 100%);
  border-radius: 24px;
  max-width: 480px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  position: relative;
}

.animation-container {
  position: relative;
  height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: visible;
}

.heart-container {
  position: relative;
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.heart-ring {
  position: absolute;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  border: 3px solid transparent;
  border-top-color: #f56c6c;
  border-right-color: #f56c6c;
  opacity: 0;
  transform: scale(0.5);
}

.heart-ring.animate-in {
  animation: ringExpand 1s ease-out forwards;
}

@keyframes ringExpand {
  0% {
    opacity: 0;
    transform: scale(0.5) rotate(0deg);
  }
  50% {
    opacity: 1;
  }
  100% {
    opacity: 0;
    transform: scale(1.3) rotate(180deg);
  }
}

.heart-main {
  width: 80px;
  height: 80px;
  color: #f56c6c;
  transform: scale(0);
  opacity: 0;
  z-index: 10;
}

.heart-main.animate-in {
  animation: heartPulse 0.8s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards;
}

@keyframes heartPulse {
  0% {
    transform: scale(0);
    opacity: 0;
  }
  60% {
    transform: scale(1.2);
    opacity: 1;
  }
  80% {
    transform: scale(0.95);
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

.sparkles {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.sparkle {
  position: absolute;
  top: 50%;
  left: 50%;
  font-size: 16px;
  color: #fbbf24;
  transform: translate(-50%, -50%) rotate(var(--angle)) translateY(calc(var(--distance) * -1)) rotate(calc(var(--angle) * -1));
  opacity: 0;
  animation: sparkleFloat 1.5s ease-out forwards;
}

@keyframes sparkleFloat {
  0% {
    opacity: 0;
    transform: translate(-50%, -50%) rotate(var(--angle)) translateY(0) rotate(calc(var(--angle) * -1)) scale(0);
  }
  20% {
    opacity: 1;
    transform: translate(-50%, -50%) rotate(var(--angle)) translateY(calc(var(--distance) * -0.5)) rotate(calc(var(--angle) * -1)) scale(1);
  }
  100% {
    opacity: 0;
    transform: translate(-50%, -50%) rotate(var(--angle)) translateY(calc(var(--distance) * -1)) rotate(calc(var(--angle) * -1)) scale(0.5);
  }
}

.checkmark {
  position: absolute;
  bottom: -10px;
  right: -10px;
  width: 50px;
  height: 50px;
  opacity: 0;
  transform: scale(0.5);
  z-index: 20;
}

.checkmark.animate-in {
  animation: checkmarkPop 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards;
}

@keyframes checkmarkPop {
  0% {
    opacity: 0;
    transform: scale(0.5);
  }
  100% {
    opacity: 1;
    transform: scale(1);
  }
}

.checkmark-svg {
  width: 50px;
  height: 50px;
}

.checkmark-circle {
  stroke: #67c23a;
  stroke-width: 3;
  stroke-dasharray: 166;
  stroke-dashoffset: 166;
  stroke-linecap: round;
  transform-origin: center;
  animation: checkmarkCircle 0.6s ease-in-out forwards;
}

@keyframes checkmarkCircle {
  0% {
    stroke-dashoffset: 166;
  }
  100% {
    stroke-dashoffset: 0;
  }
}

.checkmark-check {
  transform-origin: 50% 50%;
  stroke: #67c23a;
  stroke-width: 3;
  stroke-linecap: round;
  stroke-linejoin: round;
  stroke-dasharray: 48;
  stroke-dashoffset: 48;
  animation: checkmarkCheck 0.3s cubic-bezier(0.65, 0, 0.45, 1) 0.4s forwards;
}

@keyframes checkmarkCheck {
  0% {
    stroke-dashoffset: 48;
  }
  100% {
    stroke-dashoffset: 0;
  }
}

.content-container {
  padding: 0 30px 30px;
  text-align: center;
  opacity: 0;
  transform: translateY(20px);
}

.content-container.animate-in {
  animation: contentSlideUp 0.5s ease-out forwards;
}

@keyframes contentSlideUp {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.success-title {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 8px 0;
}

.success-message {
  font-size: 15px;
  color: #909399;
  margin: 0 0 24px 0;
}

.donation-details {
  background: #fafafa;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
  text-align: left;
  opacity: 0;
  transform: scale(0.95);
}

.donation-details.animate-in {
  animation: detailsPop 0.4s ease-out forwards;
}

@keyframes detailsPop {
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-label {
  font-size: 14px;
  color: #909399;
}

.detail-value {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  text-align: right;
}

.detail-value.highlight {
  font-size: 20px;
  color: #f56c6c;
}

.detail-value.highlight .unit {
  font-size: 14px;
  color: #909399;
  font-weight: normal;
}

.detail-value.message {
  font-style: italic;
  color: #606266;
  max-width: 60%;
  font-weight: normal;
}

.achievement-badge {
  display: flex;
  align-items: center;
  gap: 15px;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-radius: 16px;
  padding: 16px 20px;
  margin-bottom: 20px;
  text-align: left;
  opacity: 0;
  transform: translateX(-20px);
}

.achievement-badge.animate-in {
  animation: badgeSlide 0.5s ease-out forwards;
}

@keyframes badgeSlide {
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.badge-icon {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.badge-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.badge-title {
  font-size: 16px;
  font-weight: 600;
  color: #92400e;
}

.badge-desc {
  font-size: 13px;
  color: #b45309;
}

.ranking-highlight {
  background: linear-gradient(135deg, #fef9c3 0%, #fef08a 100%);
  border: 2px dashed #fbbf24;
  border-radius: 16px;
  padding: 16px;
  margin-bottom: 20px;
  text-align: left;
  opacity: 0;
  transform: scale(0.9);
}

.ranking-highlight.animate-in {
  animation: rankingPop 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards;
}

@keyframes rankingPop {
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.ranking-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #92400e;
  margin-bottom: 12px;
}

.ranking-content {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  padding: 12px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rank-badge {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #e5e7eb 0%, #d1d5db 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  color: #6b7280;
  font-size: 14px;
  flex-shrink: 0;
}

.rank-badge.gold {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(251, 191, 36, 0.4);
}

.rank-badge.silver {
  background: linear-gradient(135deg, #9ca3af 0%, #6b7280 100%);
  color: #fff;
}

.rank-badge.bronze {
  background: linear-gradient(135deg, #cd7f32 0%, #a0522d 100%);
  color: #fff;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
}

.user-name {
  font-weight: 500;
  color: #303133;
}

.ranking-item .amount {
  font-weight: 600;
  color: #f56c6c;
  font-size: 15px;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
}

.rank-up {
  font-size: 12px;
  color: #67c23a;
  background: rgba(103, 194, 58, 0.1);
  padding: 2px 8px;
  border-radius: 10px;
  animation: rankUpPulse 1s ease-in-out infinite;
}

@keyframes rankUpPulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: 10px;
  opacity: 0;
}

.action-buttons.animate-in {
  animation: buttonsFade 0.4s ease-out forwards;
}

@keyframes buttonsFade {
  to {
    opacity: 1;
  }
}

.action-buttons .el-button {
  flex: 1;
  border-radius: 12px;
  padding: 14px;
  font-size: 15px;
  font-weight: 500;
}

@media (max-width: 480px) {
  .donation-success-modal {
    max-width: 100%;
    margin: 10px;
  }
  
  .content-container {
    padding: 0 20px 20px;
  }
  
  .success-title {
    font-size: 24px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .ranking-item {
    flex-wrap: wrap;
  }
  
  .ranking-item .amount {
    width: 100%;
    margin-top: 8px;
    flex-direction: row;
    justify-content: flex-start;
  }
}
</style>
