<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-2xl font-bold text-gray-800">统计查询</h2>
    </div>

    <!-- Filters -->
    <el-card shadow="never" class="rounded-2xl border-none mb-6">
      <el-form :inline="true" :model="filters" class="flex flex-wrap items-center">
        <el-form-item label="设备类别">
          <el-select v-model="filters.categoryId" placeholder="全部分类" clearable class="w-48">
             <el-option
                v-for="item in categories"
                :key="item"
                :label="item"
                :value="item"
              />
          </el-select>
        </el-form-item>
        
        <el-form-item label="时间段">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            @change="handleDateChange"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="fetchStatistics" :loading="loading">
            <el-icon class="mr-1"><Search /></el-icon> 查询
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Statistics Cards -->
    <div class="grid grid-cols-1 md:grid-cols-4 gap-6" v-loading="loading">
      <el-card shadow="never" class="border-none rounded-2xl bg-blue-500 text-white">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-blue-100 text-sm font-medium">借用总次数</p>
            <h3 class="text-3xl font-bold mt-1">{{ stats.borrowCount }}</h3>
          </div>
          <el-icon class="text-4xl opacity-20"><Connection /></el-icon>
        </div>
      </el-card>

      <el-card shadow="never" class="border-none rounded-2xl bg-orange-500 text-white">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-orange-100 text-sm font-medium">维修总次数</p>
            <h3 class="text-3xl font-bold mt-1">{{ stats.repairCount }}</h3>
          </div>
          <el-icon class="text-4xl opacity-20"><SetUp /></el-icon>
        </div>
      </el-card>

      <el-card shadow="never" class="border-none rounded-2xl bg-rose-500 text-white">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-rose-100 text-sm font-medium">维修总费用</p>
            <h3 class="text-3xl font-bold mt-1">¥ {{ stats.totalRepairCost.toFixed(2) }}</h3>
          </div>
          <el-icon class="text-4xl opacity-20"><Coin /></el-icon>
        </div>
      </el-card>

      <el-card shadow="never" class="border-none rounded-2xl bg-gray-500 text-white">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-gray-100 text-sm font-medium">已报废数量</p>
            <h3 class="text-3xl font-bold mt-1">{{ stats.scrappedCount }}</h3>
          </div>
          <el-icon class="text-4xl opacity-20"><Delete /></el-icon>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { statisticsApi, equipmentApi } from '../api'
import { ElMessage } from 'element-plus'
import { Search, Connection, SetUp, Coin, Delete } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const loading = ref(false)
const categories = ref([])

// Default to last 30 days
const today = dayjs().format('YYYY-MM-DD')
const lastMonth = dayjs().subtract(1, 'month').format('YYYY-MM-DD')
const dateRange = ref([lastMonth, today])

const filters = ref({
  categoryId: '',
  startDate: lastMonth,
  endDate: today
})

const stats = ref({
  borrowCount: 0,
  repairCount: 0,
  totalRepairCost: 0,
  scrappedCount: 0
})

const handleDateChange = (val) => {
  if (val) {
    filters.value.startDate = val[0]
    filters.value.endDate = val[1]
  } else {
    filters.value.startDate = ''
    filters.value.endDate = ''
  }
}

const loadCategories = async () => {
  try {
    const { data } = await equipmentApi.getAll()
    const allCategories = data.map(e => e.category).filter(Boolean)
    categories.value = [...new Set(allCategories)]
  } catch (err) {
    console.error('Failed to load categories', err)
  }
}

const fetchStatistics = async () => {
  if (!filters.value.startDate || !filters.value.endDate) {
    ElMessage.warning('请选择时间段')
    return
  }
  
  loading.value = true
  try {
    const { data } = await statisticsApi.getStatistics(filters.value)
    stats.value = data
  } catch (err) {
    ElMessage.error('统计查询失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCategories()
  fetchStatistics()
})
</script>
