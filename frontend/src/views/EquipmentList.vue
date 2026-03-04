<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <div class="flex items-center space-x-4">
        <el-input
          v-model="searchQuery"
          placeholder="搜索设备名称或编号..."
          class="w-80"
          clearable
          @clear="fetchEquipment"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" plain @click="fetchEquipment">查询</el-button>
      </div>
      <el-button type="primary" class="rounded-xl shadow-lg shadow-indigo-200" @click="handleAdd">
        <el-icon class="mr-1"><Plus /></el-icon> 新增设备
      </el-button>
    </div>

    <el-card shadow="never" class="rounded-2xl border-none">
      <el-table :data="equipmentList" v-loading="loading" style="width: 100%">
        <el-table-column prop="code" label="编号" width="120" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="category" label="类别" width="120" />
        <el-table-column prop="model" label="规格型号" />
        <el-table-column prop="laboratory" label="实验室" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      custom-class="rounded-2xl"
    >
      <el-form :model="form" label-width="100px" class="px-4">
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="设备名称" required>
            <el-input v-model="form.name" />
          </el-form-item>
          <el-form-item label="设备编号" required>
            <el-input v-model="form.code" />
          </el-form-item>
          <el-form-item label="设备类别">
            <el-select v-model="form.category" placeholder="选择类别">
              <el-option label="办公设备" value="办公设备" />
              <el-option label="实验器材" value="实验器材" />
              <el-option label="电子消耗品" value="电子消耗品" />
            </el-select>
          </el-form-item>
          <el-form-item label="规格型号">
            <el-input v-model="form.model" />
          </el-form-item>
          <el-form-item label="单价">
            <el-input-number v-model="form.price" :precision="2" :step="0.1" class="!w-full" />
          </el-form-item>
          <el-form-item label="数量">
            <el-input-number v-model="form.quantity" :min="1" class="!w-full" />
          </el-form-item>
          <el-form-item label="购置日期">
            <el-date-picker v-model="form.purchaseDate" type="date" class="!w-full" />
          </el-form-item>
          <el-form-item label="生产厂家">
            <el-input v-model="form.manufacturer" />
          </el-form-item>
          <el-form-item label="保质期(月)">
            <el-input-number v-model="form.warrantyPeriod" :min="0" class="!w-full" />
          </el-form-item>
          <el-form-item label="经办人">
            <el-input v-model="form.operator" />
          </el-form-item>
          <el-form-item label="实验室">
            <el-input v-model="form.laboratory" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <div class="flex justify-end p-4 border-t">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import { equipmentApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const searchQuery = ref('')
const equipmentList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const form = ref({
  id: null,
  name: '',
  code: '',
  category: '',
  model: '',
  price: 0,
  quantity: 1,
  purchaseDate: '',
  manufacturer: '',
  warrantyPeriod: 12,
  operator: '',
  laboratory: '',
  status: 'IN_STOCK'
})

const fetchEquipment = async () => {
  loading.value = true
  try {
    const { data } = searchQuery.value 
      ? await equipmentApi.search({ keyword: searchQuery.value })
      : await equipmentApi.getAll()
    equipmentList.value = data
  } catch (err) {
    ElMessage.error('获取设备列表失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增设备'
  form.value = { id: null, name: '', code: '', category: '', model: '', price: 0, quantity: 1, purchaseDate: '', manufacturer: '', warrantyPeriod: 12, operator: '', laboratory: '', status: 'IN_STOCK' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑设备'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要报废或删除设备 [${row.name}] 吗？此操作不可逆。`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      customClass: 'modern-msgbox'
    }
  ).then(async () => {
    try {
      await equipmentApi.delete(row.id)
      ElMessage.success('删除成功')
      fetchEquipment()
    } catch (err) {
      ElMessage.error('删除失败')
    }
  })
}

const submitForm = async () => {
  try {
    if (form.value.id) {
      await equipmentApi.update(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await equipmentApi.create(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchEquipment()
  } catch (err) {
    ElMessage.error('保存失败')
  }
}

const getStatusType = (status) => {
  const types = { IN_STOCK: 'success', BORROWED: 'warning', REPAIRING: 'danger', SCRAPPED: 'info' }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = { IN_STOCK: '闲置', BORROWED: '在用', REPAIRING: '维修', SCRAPPED: '报废' }
  return labels[status] || status
}

onMounted(fetchEquipment)
</script>

<style>
.modern-msgbox {
  border-radius: 16px !important;
  border: none !important;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1) !important;
}
</style>
