<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <h2 class="text-2xl font-bold text-gray-800">设备统计查询</h2>
      <div class="flex items-center space-x-4">
        <el-select v-model="filters.categoryId" placeholder="选择类别" clearable class="w-40">
          <el-option label="办公设备" value="办公设备" />
          <el-option label="实验器材" value="实验器材" />
          <el-option label="电子消耗品" value="电子消耗品" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          :clearable="false"
        />
        <el-button type="primary" @click="fetchStats">查询</el-button>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-4 gap-6">
      <el-card shadow="hover" class="rounded-2xl border-none stats-card bg-indigo-50">
        <div class="flex flex-col items-center py-4">
          <span class="text-sm text-indigo-600 font-medium mb-1">借用次数</span>
          <span class="text-3xl font-bold text-indigo-900">{{ stats.borrowCount }}</span>
        </div>
      </el-card>
      <el-card shadow="hover" class="rounded-2xl border-none stats-card bg-amber-50">
        <div class="flex flex-col items-center py-4">
          <span class="text-sm text-amber-600 font-medium mb-1">维修次数</span>
          <span class="text-3xl font-bold text-amber-900">{{ stats.repairCount }}</span>
        </div>
      </el-card>
      <el-card shadow="hover" class="rounded-2xl border-none stats-card bg-emerald-50">
        <div class="flex flex-col items-center py-4">
          <span class="text-sm text-emerald-600 font-medium mb-1">维修总费用</span>
          <span class="text-3xl font-bold text-emerald-900">¥{{ stats.totalRepairCost.toFixed(2) }}</span>
        </div>
      </el-card>
      <el-card shadow="hover" class="rounded-2xl border-none stats-card bg-rose-50">
        <div class="flex flex-col items-center py-4">
          <span class="text-sm text-rose-600 font-medium mb-1">报废数量</span>
          <span class="text-3xl font-bold text-rose-900">{{ stats.scrappedCount }}</span>
        </div>
      </el-card>
    </div>

    <!-- Additional Visualization could be added here if needed -->
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { statisticsApi } from '../api'
import { ElMessage } from 'element-plus'

const dateRange = ref([])
const filters = ref({
  categoryId: '',
  startDate: '',
  endDate: ''
})

const stats = ref({
  borrowCount: 0,
  repairCount: 0,
  totalRepairCost: 0,
  scrappedCount: 0
})

// Default to last 30 days
const initDates = () => {
  const end = new Date()
  const start = new Date()
  start.setTime(start.getTime() - 3600 * 1000 * 24 * 30)
  dateRange.value = [
    start.toISOString().split('T')[0],
    end.toISOString().split('T')[0]
  ]
}

const fetchStats = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) {
    ElMessage.warning('请选择日期范围')
    return
  }
  
  try {
    const { data } = await statisticsApi.getStatistics({
      categoryId: filters.value.categoryId,
      startDate: dateRange.value[0],
      endDate: dateRange.value[1]
    })
    stats.value = data
  } catch (err) {
    ElMessage.error('获取统计数据失败')
  }
}

onMounted(() => {
  initDates()
  fetchStats()
})
</script>

<style scoped>
.stats-card {
  transition: transform 0.3s ease;
}
.stats-card:hover {
  transform: translateY(-5px);
}
</style>
