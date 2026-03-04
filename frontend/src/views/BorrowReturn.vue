<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <h2 class="text-2xl font-bold text-gray-800">借还登记</h2>
      <el-button type="primary" @click="openBorrowDialog">
        <el-icon class="mr-1"><Plus /></el-icon> 登记借用
      </el-button>
    </div>

    <el-card shadow="never" class="rounded-2xl border-none">
      <el-table :data="records" v-loading="loading">
        <el-table-column prop="equipment.name" label="设备名称" />
        <el-table-column prop="equipment.code" label="编号" width="120" />
        <el-table-column prop="borrower" label="借用人" width="120" />
        <el-table-column prop="borrowTime" label="借用时间">
          <template #default="{ row }">
            {{ formatDate(row.borrowTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="expectedReturnTime" label="预计归还">
          <template #default="{ row }">
            {{ formatDate(row.expectedReturnTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="actualReturnTime" label="实际归还">
          <template #default="{ row }">
            <span :class="{'text-gray-400': !row.actualReturnTime}">
              {{ formatDate(row.actualReturnTime) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'BORROWED' ? 'warning' : 'success'">
              {{ row.status === 'BORROWED' ? '在用' : '闲置' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 'BORROWED'" 
              link 
              type="primary" 
              @click="handleReturn(row)"
            >归还</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="登记借用" width="500px">
      <el-form :model="borrowForm" label-width="100px">
        <el-form-item label="选择设备" required>
          <el-select v-model="borrowForm.equipment.id" filterable placeholder="搜索设备...">
            <el-option
              v-for="item in availableEquipment"
              :key="item.id"
              :label="`${item.name} (${item.code})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="借用人" required>
          <el-input v-model="borrowForm.borrower" />
        </el-form-item>
        <el-form-item label="预计归还" required>
          <el-date-picker v-model="borrowForm.expectedReturnTime" type="datetime" class="!w-full" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitBorrow">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { borrowApi, equipmentApi } from '../api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const records = ref([])
const availableEquipment = ref([])
const dialogVisible = ref(false)
const borrowForm = ref({
  equipment: { id: null },
  borrower: '',
  expectedReturnTime: ''
})

const fetchRecords = async () => {
  loading.value = true
  try {
    const { data } = await borrowApi.getAll()
    records.value = data
  } catch (err) {
    ElMessage.error('获取借还记录失败')
  } finally {
    loading.value = false
  }
}

const openBorrowDialog = async () => {
  try {
    const { data } = await equipmentApi.getAll()
    availableEquipment.value = data.filter(e => e.status === 'IN_STOCK')
    dialogVisible.value = true
  } catch (err) {
    ElMessage.error('获取可用设备失败')
  }
}

const submitBorrow = async () => {
  try {
    await borrowApi.borrow(borrowForm.value)
    ElMessage.success('登记成功')
    dialogVisible.value = false
    fetchRecords()
  } catch (err) {
    ElMessage.error('登记失败，请检查设备状态')
  }
}

const handleReturn = async (row) => {
  try {
    await borrowApi.return(row.id)
    ElMessage.success('归还成功')
    fetchRecords()
  } catch (err) {
    ElMessage.error('归还失败')
  }
}

const formatDate = (date) => date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'

onMounted(fetchRecords)
</script>
