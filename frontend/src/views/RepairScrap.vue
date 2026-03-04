<template>
  <div class="space-y-6">
    <el-tabs v-model="activeTab" class="modern-tabs">
      <el-tab-pane label="维修记录" name="repair">
        <div class="flex justify-end mb-4">
          <el-button type="warning" @click="openRepairDialog">
            <el-icon class="mr-1"><Notification /></el-icon> 报修登记
          </el-button>
        </div>
        <el-card shadow="never" class="rounded-2xl border-none">
          <el-table :data="repairRecords">
            <el-table-column prop="equipment.name" label="设备名称" />
            <el-table-column prop="repairDate" label="报修日期" />
            <el-table-column prop="manufacturer" label="维修厂家" />
            <el-table-column prop="cost" label="维修费用">
              <template #default="{ row }">¥{{ row.cost }}</template>
            </el-table-column>
            <el-table-column prop="responsiblePerson" label="责任人" />
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleComplete(row)">修复完成</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="报废处理" name="scrap">
        <el-card shadow="never" class="rounded-2xl border-none">
          <el-table :data="allEquipment.filter(e => e.status !== 'SCRAPPED')">
            <el-table-column prop="name" label="设备名称" />
            <el-table-column prop="code" label="编号" />
            <el-table-column prop="status" label="当前状态">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button link type="danger" @click="openScrapDialog(row)">报废</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="报废记录" name="scrapHistory">
        <el-card shadow="never" class="rounded-2xl border-none">
          <el-table :data="scrapRecords">
            <el-table-column prop="equipment.name" label="设备名称" />
            <el-table-column prop="scrapDate" label="报废日期" />
            <el-table-column prop="responsiblePerson" label="经办人" />
            <el-table-column prop="reason" label="报废原因" />
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="repairDialogVisible" title="故障报修" width="500px">
      <el-form :model="repairForm" label-width="100px">
        <el-form-item label="设备" required>
          <el-select v-model="repairForm.equipment.id" filterable>
            <el-option
              v-for="item in allEquipment.filter(e => e.status === 'IN_STOCK')"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="维修厂家">
          <el-input v-model="repairForm.manufacturer" />
        </el-form-item>
        <el-form-item label="预估费用">
          <el-input-number v-model="repairForm.cost" class="!w-full" />
        </el-form-item>
        <el-form-item label="责任人">
          <el-input v-model="repairForm.responsiblePerson" />
        </el-form-item>
        <el-form-item label="情况说明">
          <el-input v-model="repairForm.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="repairDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRepair">提交报修</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="scrapDialogVisible" title="设备报废登记" width="500px">
      <el-form :model="scrapForm" label-width="100px">
        <el-form-item label="设备名称">
          <el-input :value="scrapForm.equipmentName" disabled />
        </el-form-item>
        <el-form-item label="报废原因" required>
          <el-input v-model="scrapForm.reason" type="textarea" placeholder="请输入报废原因" />
        </el-form-item>
        <el-form-item label="经办人" required>
          <el-input v-model="scrapForm.responsiblePerson" placeholder="请输入责任人" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scrapDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="submitScrap">确认报废</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { repairApi, equipmentApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const activeTab = ref('repair')
const repairRecords = ref([])
const scrapRecords = ref([])
const allEquipment = ref([])
const repairDialogVisible = ref(false)
const scrapDialogVisible = ref(false)

const repairForm = ref({
  equipment: { id: null },
  manufacturer: '',
  cost: 0,
  responsiblePerson: '',
  description: ''
})

const scrapForm = ref({
  equipmentId: null,
  equipmentName: '',
  reason: '',
  responsiblePerson: ''
})

const fetchData = async () => {
  const [repairs, equips, scraps] = await Promise.all([
    repairApi.getAll(),
    equipmentApi.getAll(),
    repairApi.getScrapRecords()
  ])
  repairRecords.value = repairs.data
  allEquipment.value = equips.data
  scrapRecords.value = scraps.data
}

const openRepairDialog = () => {
  repairForm.value = {
    equipment: { id: null },
    manufacturer: '',
    cost: 0,
    responsiblePerson: '',
    description: ''
  }
  repairDialogVisible.value = true
}

const submitRepair = async () => {
  if (!repairForm.value.equipment.id) {
    return ElMessage.warning('请选择设备')
  }
  await repairApi.report(repairForm.value)
  ElMessage.success('报修成功')
  repairDialogVisible.value = false
  fetchData()
}

const handleComplete = async (row) => {
  await repairApi.complete(row.id)
  ElMessage.success('维修完成，设备已恢复闲置状态')
  fetchData()
}

const openScrapDialog = (row) => {
  scrapForm.value = {
    equipmentId: row.id,
    equipmentName: row.name,
    reason: '',
    responsiblePerson: ''
  }
  scrapDialogVisible.value = true
}

const submitScrap = async () => {
  if (!scrapForm.value.reason || !scrapForm.value.responsiblePerson) {
    return ElMessage.warning('请填写报废原因和经办人')
  }
  await repairApi.scrap(scrapForm.value.equipmentId, {
    reason: scrapForm.value.reason,
    responsiblePerson: scrapForm.value.responsiblePerson
  })
  ElMessage.success('设备已报废')
  scrapDialogVisible.value = false
  fetchData()
}

const getStatusLabel = (status) => {
  const labels = { IN_STOCK: '闲置', BORROWED: '在用', REPAIRING: '维修', SCRAPPED: '报废' }
  return labels[status] || status
}

const getStatusType = (status) => {
  const types = { IN_STOCK: 'success', BORROWED: 'warning', REPAIRING: 'danger', SCRAPPED: 'info' }
  return types[status] || 'info'
}

onMounted(fetchData)
</script>
