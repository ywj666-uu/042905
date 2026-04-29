<template>
  <div class="donation-chart-container">
    <div class="chart-wrapper" ref="chartRef">
      <div v-if="loading" class="chart-loading">
        <el-icon class="loading-icon"><Loading /></el-icon>
        <span>加载中...</span>
      </div>
      <div v-else-if="!hasData" class="chart-empty">
        <el-icon class="empty-icon"><DocumentRemove /></el-icon>
        <span>暂无捐赠数据</span>
      </div>
      <div v-else class="chart-content">
        <VChart :option="chartOption" :autoresize="true" class="echarts" />
      </div>
    </div>
    
    <div class="chart-legend" v-if="hasData && showLegend">
      <div
        v-for="(item, index) in chartData"
        :key="index"
        class="legend-item"
        :class="{ 'is-active': activeIndex === index }"
        @mouseenter="activeIndex = index"
        @mouseleave="activeIndex = -1"
      >
        <div class="legend-color" :style="{ background: item.color }"></div>
        <div class="legend-info">
          <span class="legend-name">{{ item.name }}</span>
          <span class="legend-value">
            <span class="amount">{{ item.value }}</span>
            <span class="unit">时间币</span>
            <span class="percent">({{ item.percent }}%)</span>
          </span>
        </div>
        <div class="legend-bar">
          <div class="legend-bar-inner" :style="{ width: `${item.percent}%`, background: item.color }"></div>
        </div>
      </div>
    </div>
    
    <div class="chart-summary" v-if="showSummary && hasData">
      <div class="summary-item">
        <span class="summary-value">{{ totalAmount }}</span>
        <span class="summary-label">总捐赠金额</span>
      </div>
      <div class="summary-divider"></div>
      <div class="summary-item">
        <span class="summary-value">{{ totalCount }}</span>
        <span class="summary-label">总捐赠次数</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, markRaw } from 'vue'
import * as echarts from 'echarts'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent
} from 'echarts/components'
import { Loading, DocumentRemove } from '@element-plus/icons-vue'

use([
  CanvasRenderer,
  PieChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent
])

const props = defineProps({
  data: {
    type: Array,
    default: () => []
  },
  title: {
    type: String,
    default: '爱心捐赠分布'
  },
  showLegend: {
    type: Boolean,
    default: true
  },
  showSummary: {
    type: Boolean,
    default: true
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const chartRef = ref(null)
const activeIndex = ref(-1)

const colorPalette = [
  '#f56c6c',
  '#e6a23c',
  '#409eff',
  '#67c23a',
  '#909399',
  '#06b6d4',
  '#8b5cf6',
  '#ec4899'
]

const chartData = computed(() => {
  const data = props.data || []
  if (!data.length) return []
  
  const total = data.reduce((sum, item) => sum + (item.value || 0), 0)
  
  return data.map((item, index) => ({
    ...item,
    name: item.name || '其他',
    value: item.value || 0,
    percent: total > 0 ? Math.round((item.value / total) * 100) : 0,
    color: item.color || colorPalette[index % colorPalette.length]
  }))
})

const totalAmount = computed(() => {
  return (props.data || []).reduce((sum, item) => sum + (item.value || 0), 0)
})

const totalCount = computed(() => {
  return (props.data || []).length
})

const hasData = computed(() => {
  return chartData.value.length > 0
})

const chartOption = computed(() => {
  if (!hasData.value) return {}
  
  return {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      formatter: (params) => {
        const percent = params.percent.toFixed(1)
        return `
          <div style="padding: 8px 12px;">
            <div style="font-weight: 600; margin-bottom: 8px;">${params.name}</div>
            <div style="display: flex; justify-content: space-between; gap: 20px;">
              <span style="color: #909399;">捐赠金额:</span>
              <span style="font-weight: 600; color: #303133;">${params.value} 时间币</span>
            </div>
            <div style="display: flex; justify-content: space-between; gap: 20px; margin-top: 4px;">
              <span style="color: #909399;">占比:</span>
              <span style="font-weight: 600; color: ${params.color};">${percent}%</span>
            </div>
          </div>
        `
      },
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#ebeef5',
      borderWidth: 1,
      borderRadius: 8,
      padding: 0,
      textStyle: {
        fontSize: 13
      }
    },
    series: [
      {
        name: props.title,
        type: 'pie',
        radius: ['45%', '75%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold',
            formatter: (params) => {
              return `{a|${params.name}}\n{b|${params.value} 时间币}`
            },
            rich: {
              a: {
                fontSize: 16,
                fontWeight: 'bold',
                lineHeight: 24,
                color: '#303133'
              },
              b: {
                fontSize: 14,
                color: '#f56c6c',
                lineHeight: 20
              }
            }
          },
          itemStyle: {
            shadowBlur: 20,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.2)'
          },
          scale: true,
          scaleSize: 10
        },
        labelLine: {
          show: false
        },
        data: chartData.value.map((item, index) => ({
          value: item.value,
          name: item.name,
          itemStyle: {
            color: item.color,
            borderType: index === activeIndex.value ? 'dashed' : 'solid',
            borderColor: index === activeIndex.value ? '#303133' : '#fff'
          }
        })),
        animationType: 'scale',
        animationEasing: 'elasticOut',
        animationDelay: (idx) => idx * 100,
        animationDuration: 1000
      }
    ],
    graphic: [
      {
        type: 'text',
        left: 'center',
        top: '42%',
        style: {
          text: '爱心',
          textAlign: 'center',
          fill: '#909399',
          fontSize: 14,
          fontWeight: 500
        }
      },
      {
        type: 'text',
        left: 'center',
        top: '52%',
        style: {
          text: `${totalAmount.value}`,
          textAlign: 'center',
          fill: '#f56c6c',
          fontSize: 28,
          fontWeight: 'bold'
        }
      },
      {
        type: 'text',
        left: 'center',
        top: '62%',
        style: {
          text: '时间币',
          textAlign: 'center',
          fill: '#909399',
          fontSize: 12
        }
      }
    ]
  }
})

watch(activeIndex, (newIndex) => {
  if (!chartRef.value || !chartRef.value.chart) return
  
  const chart = chartRef.value.chart
  
  if (newIndex >= 0) {
    chart.dispatchAction({
      type: 'highlight',
      seriesIndex: 0,
      dataIndex: newIndex
    })
  } else {
    chart.dispatchAction({
      type: 'downplay',
      seriesIndex: 0
    })
  }
})

onMounted(() => {
})

onUnmounted(() => {
})
</script>

<style scoped>
.donation-chart-container {
  width: 100%;
}

.chart-wrapper {
  position: relative;
  min-height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-loading,
.chart-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: #909399;
  font-size: 14px;
}

.loading-icon,
.empty-icon {
  font-size: 48px;
}

.loading-icon {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.chart-content {
  width: 100%;
  height: 300px;
}

.echarts {
  width: 100%;
  height: 100%;
}

.chart-legend {
  margin-top: 20px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}

.legend-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px;
  background: #fafafa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.legend-item:hover,
.legend-item.is-active {
  background: #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #ebeef5;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 4px;
  flex-shrink: 0;
}

.legend-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.legend-name {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.legend-value {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.legend-value .amount {
  font-weight: 600;
  color: #f56c6c;
  font-size: 16px;
}

.legend-value .unit {
  font-size: 12px;
  color: #909399;
}

.legend-value .percent {
  font-size: 12px;
  color: #606266;
}

.legend-bar {
  height: 4px;
  background: #ebeef5;
  border-radius: 2px;
  overflow: hidden;
}

.legend-bar-inner {
  height: 100%;
  border-radius: 2px;
  transition: width 0.5s ease;
}

.chart-summary {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 40px;
  margin-top: 24px;
  padding: 20px;
  background: linear-gradient(135deg, #fff5f5 0%, #fff7e6 100%);
  border-radius: 12px;
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.summary-value {
  font-size: 32px;
  font-weight: bold;
  color: #f56c6c;
  background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.summary-label {
  font-size: 13px;
  color: #909399;
}

.summary-divider {
  width: 1px;
  height: 40px;
  background: #ebeef5;
}

@media (max-width: 768px) {
  .chart-content {
    height: 250px;
  }
  
  .chart-legend {
    grid-template-columns: 1fr;
  }
  
  .chart-summary {
    flex-direction: column;
    gap: 16px;
  }
  
  .summary-divider {
    width: 60px;
    height: 1px;
  }
}
</style>
