<template>
  <div 
    class="lazy-image-container"
    :class="{ 'is-loading': loading, 'is-loaded': loaded, 'is-error': error }"
    ref="containerRef"
  >
    <div v-if="showPlaceholder && (loading || error)" class="lazy-placeholder">
      <el-icon v-if="!error" class="placeholder-icon"><Picture /></el-icon>
      <el-icon v-else class="placeholder-icon error"><PictureFilled /></el-icon>
      <span v-if="error" class="placeholder-text">加载失败</span>
    </div>
    
    <img
      v-if="!error && (src || placeholderSrc)"
      :src="currentSrc"
      :alt="alt"
      :class="{ 'blur-loading': loading }"
      class="lazy-image"
      :width="width"
      :height="height"
      role="img"
      :aria-label="ariaLabel"
      loading="lazy"
      @load="handleLoad"
      @error="handleError"
    />
    
    <div v-if="showProgress && loading" class="lazy-progress">
      <div class="progress-bar">
        <div class="progress-bar-inner"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { useIntersectionObserver, useBreakpoints } from '@vueuse/core'
import { Picture, PictureFilled } from '@element-plus/icons-vue'

const props = defineProps({
  src: {
    type: String,
    default: ''
  },
  alt: {
    type: String,
    default: ''
  },
  ariaLabel: {
    type: String,
    default: ''
  },
  placeholderSrc: {
    type: String,
    default: ''
  },
  width: {
    type: [Number, String],
    default: 'auto'
  },
  height: {
    type: [Number, String],
    default: 'auto'
  },
  showPlaceholder: {
    type: Boolean,
    default: true
  },
  showProgress: {
    type: Boolean,
    default: false
  },
  lazy: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['load', 'error'])

const containerRef = ref(null)
const loading = ref(false)
const loaded = ref(false)
const error = ref(false)
const currentSrc = ref('')

const breakpoints = useBreakpoints({
  mobile: 0,
  tablet: 768,
  desktop: 1200
})

const isMobile = breakpoints.smaller('tablet')

const webpSrc = computed(() => {
  if (!props.src) return ''
  if (props.src.endsWith('.webp')) return props.src
  return props.src.replace(/\.(jpg|jpeg|png|gif)$/i, '.webp')
})

const lowResSrc = computed(() => {
  if (!props.src) return ''
  const baseUrl = props.src.split('?')[0]
  const query = props.src.includes('?') ? props.src.split('?')[1] : ''
  const params = new URLSearchParams(query)
  
  if (isMobile.value) {
    if (!params.has('w')) params.set('w', '400')
    if (!params.has('q')) params.set('q', '60')
  }
  
  const newQuery = params.toString()
  return newQuery ? `${baseUrl}?${newQuery}` : baseUrl
})

function loadImage() {
  if (loading.value || loaded.value) return
  
  loading.value = true
  error.value = false
  
  if (isMobile.value && props.src) {
    currentSrc.value = lowResSrc.value
  } else {
    currentSrc.value = props.placeholderSrc || props.src
  }
}

function handleLoad() {
  loading.value = false
  loaded.value = true
  emit('load')
}

function handleError(e) {
  if (currentSrc.value === webpSrc.value && props.src) {
    currentSrc.value = props.src
    return
  }
  
  if (currentSrc.value === lowResSrc.value && props.src) {
    currentSrc.value = props.src
    return
  }
  
  loading.value = false
  error.value = true
  emit('error', e)
}

let stopObserver = null

onMounted(() => {
  if (props.lazy && containerRef.value) {
    stopObserver = useIntersectionObserver(
      containerRef,
      ([{ isIntersecting }]) => {
        if (isIntersecting) {
          loadImage()
          if (stopObserver) stopObserver()
        }
      },
      {
        rootMargin: '100px',
        threshold: 0.1
      }
    )
  } else {
    loadImage()
  }
})

onUnmounted(() => {
  if (stopObserver) stopObserver()
})

watch(() => props.src, () => {
  loaded.value = false
  error.value = false
  loading.value = false
  currentSrc.value = ''
  if (!props.lazy) {
    loadImage()
  }
})

defineExpose({
  load: loadImage
})
</script>

<style scoped>
.lazy-image-container {
  position: relative;
  display: inline-block;
  overflow: hidden;
  background: #f5f7fa;
  container-type: inline-size;
  container-name: lazy-image;
}

.lazy-image-container.is-loading {
  animation: skeletonPulse 2s ease-in-out infinite;
}

@keyframes skeletonPulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.8; }
}

.lazy-placeholder {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  z-index: 1;
}

.placeholder-icon {
  font-size: 48px;
  color: #c0c4cc;
}

.placeholder-icon.error {
  color: #f56c6c;
}

.placeholder-text {
  margin-top: 8px;
  font-size: 14px;
  color: #909399;
}

.lazy-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: opacity 0.3s ease, filter 0.3s ease;
}

.lazy-image.blur-loading {
  filter: blur(8px);
  opacity: 0.7;
}

.lazy-image-container.is-loaded .lazy-image {
  filter: blur(0);
  opacity: 1;
}

.lazy-progress {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: #e4e7ed;
  z-index: 2;
}

.progress-bar {
  height: 100%;
  overflow: hidden;
}

.progress-bar-inner {
  width: 30%;
  height: 100%;
  background: linear-gradient(90deg, #f56c6c, #e6a23c);
  animation: progressMove 1.5s ease-in-out infinite;
}

@keyframes progressMove {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(400%); }
}

@container lazy-image (max-width: 200px) {
  .placeholder-icon {
    font-size: 32px;
  }
  
  .placeholder-text {
    font-size: 12px;
  }
}
</style>
