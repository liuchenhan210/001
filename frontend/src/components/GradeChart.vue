<template>
  <div ref="chartRef" style="width:100%;height:300px;"></div>
</template>

<script setup>
import { ref, onMounted, watch, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  grades: { type: Array, default: () => [] },
  title: { type: String, default: '成绩分布' }
})

const chartRef = ref(null)
let chartInstance = null

function initChart() {
  if (!chartRef.value) return
  if (chartInstance) chartInstance.dispose()
  chartInstance = echarts.init(chartRef.value)
  updateChart()
}

function updateChart() {
  if (!chartInstance) return
  const names = props.grades.map(g => g.courseName || g.course?.name || '未知课程')
  const scores = props.grades.map(g => g.score || 0)

  const option = {
    title: { text: props.title, left: 'center', textStyle: { fontSize: 14 } },
    tooltip: { trigger: 'axis', formatter: params => {
      const p = params[0]
      return `${p.name}<br/>成绩: ${p.value}分`
    }},
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: names,
      axisLabel: { rotate: 30, fontSize: 11, interval: 0 }
    },
    yAxis: { type: 'value', min: 0, max: 100, axisLabel: { formatter: '{value}分' } },
    series: [{
      type: 'bar',
      data: scores.map(s => ({
        value: s,
        itemStyle: {
          color: s >= 90 ? '#67c23a' : s >= 80 ? '#409eff' : s >= 70 ? '#e6a23c' : s >= 60 ? '#f56c6c' : '#f56c6c'
        }
      })),
      barWidth: '50%',
      label: { show: true, position: 'top', formatter: p => p.value + '分' }
    }]
  }
  chartInstance.setOption(option)
}

watch(() => props.grades, () => {
  updateChart()
}, { deep: true })

onMounted(() => {
  initChart()
})

onBeforeUnmount(() => {
  if (chartInstance) chartInstance.dispose()
})
</script>
