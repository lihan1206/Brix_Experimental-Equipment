<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <h2 class="text-2xl font-bold text-gray-800">易耗品消耗统计与分析</h2>
      <div class="flex items-center space-x-4">
        <el-input v-model="semester" placeholder="输入学期，如：2025秋季" @clear="fetchStats" clearable class="w-60">
          <template #append>
            <el-button @click="fetchStats">查询</el-button>
          </template>
        </el-input>
      </div>
    </div>

    <el-tabs v-model="activeTab" class="modern-tabs bg-white p-6 rounded-2xl shadow-sm">
      <el-tab-pane label="待采购清单" name="unpurchased">
        <div class="mb-4 text-sm text-gray-500">
          提示：此处显示已审批计划中尚未领用完的物品。
        </div>
        <el-table :data="unpurchased" stripe style="width: 100%">
          <el-table-column prop="itemName" label="物品名称" />
          <el-table-column prop="laboratory" label="实验室" />
          <el-table-column prop="plannedQuantity" label="计划数量" width="100" />
          <el-table-column prop="actualQuantity" label="已领用" width="100" />
          <el-table-column prop="remainingQuantity" label="待领用/采购" width="120">
            <template #default="{ row }">
              <span class="text-orange-600 font-bold">{{ row.remainingQuantity }}</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="消耗对比分析" name="comparison">
        <el-table :data="comparison" stripe border style="width: 100%">
          <el-table-column prop="itemName" label="物品名称" />
          <el-table-column prop="laboratory" label="实验室" />
          <el-table-column prop="plannedQuantity" label="计划值" width="100" align="center" />
          <el-table-column prop="actualQuantity" label="实际消耗" width="100" align="center" />
          <el-table-column label="消耗比例" width="150" align="center">
            <template #default="{ row }">
              <el-progress 
                :percentage="calculatePercentage(row)" 
                :status="getProgressStatus(row)"
              />
            </template>
          </el-table-column>
          <el-table-column prop="remainingQuantity" label="差异/余额" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.remainingQuantity < 0 ? 'danger' : 'success'">
                {{ row.remainingQuantity }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="实验室消耗汇总" name="labSummary">
        <el-table :data="labSummary" stripe style="width: 100%">
          <el-table-column prop="laboratory" label="实验室" />
          <el-table-column prop="totalItems" label="物品种类" width="100" />
          <el-table-column prop="totalConsumption" label="总领用量" width="120" />
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="物品消耗汇总" name="itemSummary">
        <el-table :data="itemSummary" stripe style="width: 100%">
          <el-table-column prop="itemName" label="物品名称" />
          <el-table-column prop="totalLabs" label="领用实验室数" width="150" />
          <el-table-column prop="totalConsumption" label="全校消耗总额" width="150" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { consumableApi } from '../api'
import { ElMessage } from 'element-plus'

const activeTab = ref('unpurchased')
const semester = ref('')
const comparison = ref([])
const unpurchased = ref([])

const fetchStats = async () => {
  try {
    const params = semester.value ? { semester: semester.value } : {}
    const [compRes, unpRes] = await Promise.all([
      consumableApi.getComparison(params),
      consumableApi.getUnpurchased(params)
    ])
    comparison.value = compRes.data
    unpurchased.value = unpRes.data
  } catch (err) {
    ElMessage.error('获取统计数据失败')
  }
}

const labSummary = computed(() => {
  const summary = {}
  comparison.value.forEach(item => {
    if (!summary[item.laboratory]) {
      summary[item.laboratory] = { laboratory: item.laboratory, totalItems: 0, totalConsumption: 0 }
    }
    summary[item.laboratory].totalItems += 1
    summary[item.laboratory].totalConsumption += item.actualQuantity
  })
  return Object.values(summary)
})

const itemSummary = computed(() => {
  const summary = {}
  comparison.value.forEach(item => {
    if (!summary[item.itemName]) {
      summary[item.itemName] = { itemName: item.itemName, totalLabs: 0, totalConsumption: 0 }
    }
    summary[item.itemName].totalLabs += 1
    summary[item.itemName].totalConsumption += item.actualQuantity
  })
  return Object.values(summary)
})

const calculatePercentage = (row) => {
  if (!row.plannedQuantity) return 0
  const p = Math.round((row.actualQuantity / row.plannedQuantity) * 100)
  return Math.min(p, 100)
}

const getProgressStatus = (row) => {
  const p = calculatePercentage(row)
  if (p >= 100) return 'exception'
  if (p >= 80) return 'warning'
  return 'success'
}

onMounted(fetchStats)
</script>

<style scoped>
.modern-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: 500;
  padding: 0 24px;
}
.modern-tabs :deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 3px;
}
</style>
