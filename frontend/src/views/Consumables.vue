<template>
  <div class="space-y-6">
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <el-card shadow="never" class="rounded-2xl border-none">
        <template #header>
          <div class="flex justify-between items-center">
            <span class="font-bold">计划申报</span>
            <el-button type="primary" size="small" @click="openPlanDialog">新增计划</el-button>
          </div>
        </template>
        <el-table :data="plans">
          <el-table-column prop="semester" label="学期" width="100" />
          <el-table-column prop="itemName" label="物品" />
          <el-table-column prop="quantity" label="数量" width="70" />
          <el-table-column prop="laboratory" label="实验室" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <div v-if="row.status === 'PENDING'" class="flex space-x-2">
                <el-button link type="primary" @click="handleApprovePlan(row)">通过</el-button>
                <el-button link type="danger" @click="handleRejectPlan(row)">拒绝</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card shadow="never" class="rounded-2xl border-none">
        <template #header>
          <div class="flex justify-between items-center">
            <span class="font-bold">领用记录</span>
            <el-button type="success" size="small" @click="openUsageDialog">登记领用</el-button>
          </div>
        </template>
        <el-table :data="usage">
          <el-table-column prop="itemName" label="物品" />
          <el-table-column prop="quantity" label="数量" width="70" />
          <el-table-column prop="user" label="领用人" />
          <el-table-column prop="type" label="类型" width="90">
            <template #default="{ row }">
              <el-tag :type="row.type === 'PLANNED' ? '' : 'warning'">{{ row.type === 'PLANNED' ? '计划内' : '计划外' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <div v-if="row.status === 'PENDING'" class="flex space-x-2">
                <el-button link type="primary" @click="handleApproveUsage(row)">通过</el-button>
                <el-button link type="danger" @click="handleRejectUsage(row)">拒绝</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- Plan Dialog -->
    <el-dialog v-model="planDialogVisible" title="新增申报计划" width="500px">
      <el-form :model="planForm" label-width="100px">
        <el-form-item label="学期" required>
          <el-input v-model="planForm.semester" placeholder="例如：2025秋季" />
        </el-form-item>
        <el-form-item label="物品名称" required>
          <el-input v-model="planForm.itemName" />
        </el-form-item>
        <el-form-item label="数量" required>
          <el-input-number v-model="planForm.quantity" :min="1" class="!w-full" />
        </el-form-item>
        <el-form-item label="实验室" required>
          <el-input v-model="planForm.laboratory" />
        </el-form-item>
        <el-form-item label="申报原因">
          <el-input v-model="planForm.reason" type="textarea" />
        </el-form-item>
        <el-form-item label="申报人" required>
          <el-input v-model="planForm.applicant" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="planDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPlan">提交申报</el-button>
      </template>
    </el-dialog>

    <!-- Usage Dialog -->
    <el-dialog v-model="usageDialogVisible" title="登记领用" width="500px">
      <el-form :model="usageForm" label-width="100px">
        <el-form-item label="物品名称" required>
          <el-input v-model="usageForm.itemName" />
        </el-form-item>
        <el-form-item label="数量" required>
          <el-input-number v-model="usageForm.quantity" :min="1" class="!w-full" />
        </el-form-item>
        <el-form-item label="实验室" required>
          <el-input v-model="usageForm.laboratory" />
        </el-form-item>
        <el-form-item label="领用人" required>
          <el-input v-model="usageForm.user" />
        </el-form-item>
        <el-form-item label="领用类型" required>
          <el-radio-group v-model="usageForm.type">
            <el-radio label="PLANNED">计划内</el-radio>
            <el-radio label="UNPLANNED">计划外</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="领用原因" :required="usageForm.type === 'UNPLANNED'">
          <el-input v-model="usageForm.reason" type="textarea" :placeholder="usageForm.type === 'UNPLANNED' ? '计划外领用需说明原因' : ''" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="usageDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitUsage">确认领用</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { consumableApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const plans = ref([])
const usage = ref([])
const planDialogVisible = ref(false)
const usageDialogVisible = ref(false)

const planForm = ref({
  semester: '',
  itemName: '',
  quantity: 1,
  laboratory: '',
  reason: '',
  applicant: ''
})

const usageForm = ref({
  itemName: '',
  quantity: 1,
  laboratory: '',
  user: '',
  type: 'PLANNED',
  reason: ''
})

const fetchData = async () => {
  const [plansRes, usageRes] = await Promise.all([
    consumableApi.getPlans(),
    consumableApi.getUsage()
  ])
  plans.value = plansRes.data
  usage.value = usageRes.data
}

const openPlanDialog = () => {
  planForm.value = { semester: '', itemName: '', quantity: 1, laboratory: '', reason: '', applicant: '' }
  planDialogVisible.value = true
}

const submitPlan = async () => {
  if (!planForm.value.semester || !planForm.value.itemName || !planForm.value.laboratory || !planForm.value.applicant) {
    return ElMessage.warning('请填写必要信息')
  }
  await consumableApi.createPlan(planForm.value)
  ElMessage.success('申报计划提交成功')
  planDialogVisible.value = false
  fetchData()
}

const openUsageDialog = () => {
  usageForm.value = { itemName: '', quantity: 1, laboratory: '', user: '', type: 'PLANNED', reason: '' }
  usageDialogVisible.value = true
}

const submitUsage = async () => {
  if (!usageForm.value.itemName || !usageForm.value.laboratory || !usageForm.value.user) {
    return ElMessage.warning('请填写必要信息')
  }
  if (usageForm.value.type === 'UNPLANNED' && !usageForm.value.reason) {
    return ElMessage.warning('计划外领用请说明原因')
  }
  await consumableApi.registerUsage(usageForm.value)
  ElMessage.success(usageForm.value.type === 'UNPLANNED' ? '申请已提交，等待审批' : '领用成功')
  usageDialogVisible.value = false
  fetchData()
}

const handleApprovePlan = async (row) => {
  await consumableApi.approvePlan(row.id)
  ElMessage.success('计划已批准')
  fetchData()
}

const handleRejectPlan = async (row) => {
  await consumableApi.rejectPlan(row.id)
  ElMessage.info('计划已否决')
  fetchData()
}

const handleApproveUsage = async (row) => {
  await consumableApi.approveUsage(row.id)
  ElMessage.success('领用申请已批准')
  fetchData()
}

const handleRejectUsage = async (row) => {
  await consumableApi.rejectUsage(row.id)
  ElMessage.info('领用申请已否决')
  fetchData()
}

const getStatusType = (status) => {
  const types = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = { PENDING: '待审批', APPROVED: '通过', REJECTED: '驳回' }
  return labels[status] || status
}

onMounted(fetchData)
</script>
