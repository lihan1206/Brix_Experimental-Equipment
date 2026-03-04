<template>
  <div class="space-y-6">
    <div class="grid grid-cols-1 md:grid-cols-4 gap-6">
      <el-card shadow="never" class="border-none rounded-2xl bg-indigo-500 text-white">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-indigo-100 text-sm font-medium">总设备数</p>
            <h3 class="text-3xl font-bold mt-1">{{ stats.total }}</h3>
          </div>
          <el-icon class="text-4xl opacity-20"><Monitor /></el-icon>
        </div>
      </el-card>
      
      <el-card shadow="never" class="border-none rounded-2xl bg-emerald-500 text-white">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-emerald-100 text-sm font-medium">闲置设备</p>
            <h3 class="text-3xl font-bold mt-1">{{ stats.inStock }}</h3>
          </div>
          <el-icon class="text-4xl opacity-20"><CircleCheck /></el-icon>
        </div>
      </el-card>
      
      <el-card shadow="never" class="border-none rounded-2xl bg-amber-500 text-white">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-amber-100 text-sm font-medium">在用设备</p>
            <h3 class="text-3xl font-bold mt-1">{{ stats.borrowed }}</h3>
          </div>
          <el-icon class="text-4xl opacity-20"><Switch /></el-icon>
        </div>
      </el-card>
      
      <el-card shadow="never" class="border-none rounded-2xl bg-rose-500 text-white">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-rose-100 text-sm font-medium">故障维修</p>
            <h3 class="text-3xl font-bold mt-1">{{ stats.repairing }}</h3>
          </div>
          <el-icon class="text-4xl opacity-20"><Warning /></el-icon>
        </div>
      </el-card>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <el-card shadow="never" class="rounded-2xl border-none">
        <template #header>
          <div class="font-bold text-gray-700">最近动态</div>
        </template>
        <el-timeline>
          <el-timeline-item
            v-for="(activity, index) in activities"
            :key="index"
            :type="activity.type"
            :timestamp="activity.timestamp"
          >
            {{ activity.content }}
          </el-timeline-item>
        </el-timeline>
      </el-card>

      <el-card shadow="never" class="rounded-2xl border-none">
        <template #header>
          <div class="font-bold text-gray-700">设备状态占比</div>
        </template>
        <div ref="chartRef" class="h-64"></div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { Monitor, CircleCheck, Switch, Warning } from '@element-plus/icons-vue'
import { equipmentApi } from '../api'
import * as echarts from 'echarts'

const stats = ref({
  total: 0,
  inStock: 0,
  borrowed: 0,
  repairing: 0,
  scrapped: 0
})

const chartRef = ref(null)
let chart = null

const activities = ref([
  { content: '奥林巴斯显微镜 登记入库', timestamp: '2024-02-27 10:00', type: 'primary' },
  { content: '万级超净工作台 正在维修中', timestamp: '2024-02-27 09:30', type: 'danger' },
  { content: '高硼硅烧杯 500ml 计划申报已通过', timestamp: '2024-02-26 15:00', type: 'success' }
])

const initChart = () => {
  if (!chartRef.value) return
  chart = echarts.init(chartRef.value)
  updateChart()
}

const updateChart = () => {
  if (!chart) return
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: '0%',
      left: 'center',
      itemWidth: 10,
      itemHeight: 10,
      textStyle: {
        fontSize: 12
      }
    },
    color: ['#10b981', '#f59e0b', '#f43f5e', '#64748b'],
    series: [
      {
        name: '设备状态',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: stats.value.inStock, name: '闲置' },
          { value: stats.value.borrowed, name: '在用' },
          { value: stats.value.repairing, name: '维修' },
          { value: stats.value.scrapped, name: '报废' }
        ]
      }
    ]
  }
  chart.setOption(option)
}

onMounted(async () => {
  try {
    const { data } = await equipmentApi.getAll()
    stats.value.total = data.length
    stats.value.inStock = data.filter(e => e.status === 'IN_STOCK').length
    stats.value.borrowed = data.filter(e => e.status === 'BORROWED').length
    stats.value.repairing = data.filter(e => e.status === 'REPAIRING').length
    stats.value.scrapped = data.filter(e => e.status === 'SCRAPPED').length
    
    initChart()
    window.addEventListener('resize', () => chart?.resize())
  } catch (err) {
    console.error(err)
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', () => chart?.resize())
  chart?.dispose()
})

watch(stats, () => {
  updateChart()
}, { deep: true })
</script>
