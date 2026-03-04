<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <h2 class="text-2xl font-bold text-gray-800">实验室治理与运行维护</h2>
      <el-button type="primary" size="large" @click="openTaskDialog">新增维护任务</el-button>
    </div>

    <!-- Alert Section -->
    <div v-if="warrantyAlerts.length > 0" class="bg-red-50 border border-red-200 rounded-2xl p-6 mb-6">
      <div class="flex items-center mb-4 text-red-700">
        <el-icon class="mr-2 text-xl"><BellFilled /></el-icon>
        <span class="font-bold">质保过期预警 ({{ warrantyAlerts.length }})</span>
      </div>
      <el-table :data="warrantyAlerts" size="small" style="width: 100%; background: transparent">
        <el-table-column prop="code" label="编号" width="120" />
        <el-table-column prop="name" label="设备名称" />
        <el-table-column prop="laboratory" label="实验室" />
        <el-table-column label="到期日期" width="150">
          <template #default="{ row }">
            <span class="text-red-600 font-bold">{{ calculateExpiry(row) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <!-- Maintenance Tasks -->
      <el-card shadow="never" class="md:col-span-2 rounded-2xl border-none">
        <template #header>
          <div class="flex justify-between items-center">
            <span class="font-bold">日常维护检查清单</span>
          </div>
        </template>
        <el-table :data="tasks" stripe>
          <el-table-column prop="taskName" label="任务名称" />
          <el-table-column prop="laboratory" label="实验室" width="120" />
          <el-table-column prop="frequency" label="周期" width="100">
            <template #default="{ row }">
              <el-tag size="small">{{ getFrequencyLabel(row.frequency) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="nextCheck" label="下轮检查" width="120" />
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <div class="flex space-x-2">
                <el-button link type="success" @click="handleComplete(row)">标记完成</el-button>
                <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- Quick Summary -->
      <div class="space-y-6">
        <el-card shadow="hover" class="rounded-2xl border-none bg-indigo-600 text-white">
          <div class="text-sm opacity-80 mb-1">活跃检查任务</div>
          <div class="text-3xl font-bold">{{ tasks.length }}</div>
        </el-card>
        <el-card shadow="hover" class="rounded-2xl border-none bg-orange-500 text-white">
          <div class="text-sm opacity-80 mb-1">即将过期设备</div>
          <div class="text-3xl font-bold">{{ warrantyAlerts.length }}</div>
        </el-card>
      </div>
    </div>

    <!-- Add Task Dialog -->
    <el-dialog v-model="dialogVisible" title="新增维护任务" width="450px">
      <el-form :model="taskForm" label-width="100px">
        <el-form-item label="任务名称" required>
          <el-input v-model="taskForm.taskName" placeholder="如：灭火器检查" />
        </el-form-item>
        <el-form-item label="实验室" required>
          <el-input v-model="taskForm.laboratory" placeholder="输入实验室名称" />
        </el-form-item>
        <el-form-item label="检查周期">
          <el-select v-model="taskForm.frequency" class="w-full">
            <el-option label="每周" value="Weekly" />
            <el-option label="每月" value="Monthly" />
            <el-option label="每年" value="Yearly" />
          </el-select>
        </el-form-item>
        <el-form-item label="检查时间">
          <el-date-picker v-model="taskForm.nextCheck" type="date" value-format="YYYY-MM-DD" class="!w-full" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitTask">创建任务</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { governanceApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { BellFilled } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const warrantyAlerts = ref([])
const tasks = ref([])
const dialogVisible = ref(false)
const taskForm = ref({
  taskName: '',
  laboratory: '',
  frequency: 'Monthly',
  nextCheck: ''
})

const fetchData = async () => {
  try {
    const [alertsRes, tasksRes] = await Promise.all([
      governanceApi.getWarrantyAlerts(),
      governanceApi.getMaintenanceTasks()
    ])
    warrantyAlerts.value = alertsRes.data
    tasks.value = tasksRes.data
  } catch (err) {
    ElMessage.error('获取治理数据失败')
  }
}

const getFrequencyLabel = (freq) => {
  const labels = { Weekly: '每周', Monthly: '每月', Yearly: '每年' }
  return labels[freq] || freq
}

const openTaskDialog = () => {
  taskForm.value = { taskName: '', laboratory: '', frequency: 'Monthly', nextCheck: dayjs().format('YYYY-MM-DD') }
  dialogVisible.value = true
}

const submitTask = async () => {
  if (!taskForm.value.taskName || !taskForm.value.laboratory) return ElMessage.warning('请填写必要字段')
  await governanceApi.createMaintenanceTask(taskForm.value)
  ElMessage.success('维护任务已创建')
  dialogVisible.value = false
  fetchData()
}

const handleComplete = async (row) => {
  await governanceApi.completeMaintenanceTask(row.id)
  ElMessage.success('任务已标记完成，已自动更新下一周期时间')
  fetchData()
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该维护任务吗？')
  await governanceApi.deleteMaintenanceTask(row.id)
  ElMessage.info('任务已删除')
  fetchData()
}

onMounted(fetchData)
</script>
