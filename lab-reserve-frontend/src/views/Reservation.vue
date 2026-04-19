<template>
  <div class="reservation-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约管理</span>
          <el-button type="primary" @click="handleAdd">创建预约</el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="设备名称">
          <el-input v-model="queryForm.deviceName" placeholder="请输入设备名称" style="width: 200px" />
        </el-form-item>
        <el-form-item label="预约状态">
          <el-select v-model="queryForm.status" placeholder="全部" clearable style="width: 150px">
            <el-option label="全部" value="" />
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已取消" value="CANCELLED" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userName" label="用户名称" />
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="startTime" label="开始时间" />
        <el-table-column prop="endTime" label="结束时间" />
        <el-table-column prop="statusDesc" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="用途" show-overflow-tooltip />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" type="success" size="small" @click="handleApprove(row)">通过</el-button>
            <el-button v-if="row.status === 'PENDING'" type="danger" size="small" @click="handleReject(row)">拒绝</el-button>
            <el-button v-if="row.status === 'PENDING'" type="warning" size="small" @click="handleCancel(row)">取消</el-button>
            <el-button v-if="row.status === 'APPROVED'" type="primary" size="small" @click="handleComplete(row)">完成</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 20px; display: flex; justify-content: space-between; align-items: center;">
        <div>
          <el-button type="success" :disabled="selectedRows.length === 0" @click="handleBatchApprove">批量通过</el-button>
          <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchReject">批量拒绝</el-button>
        </div>
        <el-pagination
          v-model:current-page="queryForm.pageNum"
          v-model:page-size="queryForm.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleQuery"
          @current-change="handleQuery"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="创建预约" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="设备" prop="deviceId">
          <el-select v-model="form.deviceId" placeholder="请选择设备" style="width: 100%">
            <el-option
              v-for="device in availableDevices"
              :key="device.id"
              :label="`${device.name} - ${device.statusDesc}`"
              :value="device.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="请选择开始时间"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="请选择结束时间"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="用途" prop="purpose">
          <el-input v-model="form.purpose" type="textarea" :rows="3" placeholder="请输入用途" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="remarkDialogVisible" :title="remarkDialogTitle" width="500px">
      <el-form :model="remarkForm" :rules="remarkRules" ref="remarkFormRef" label-width="100px">
        <el-form-item label="备注" prop="remark">
          <el-input v-model="remarkForm.remark" type="textarea" :rows="4" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="remarkDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRemarkSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { getReservationList, createReservation, approveReservation, rejectReservation, cancelReservation, completeReservation, deleteReservation, batchApprove, type Reservation, type ReservationDTO } from '@/api/reservation'
import { getDeviceList, type Device } from '@/api/device'
import { useRoute } from 'vue-router'

const route = useRoute()

const tableData = ref<Reservation[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const remarkDialogVisible = ref(false)
const remarkDialogTitle = ref('')
const formRef = ref<FormInstance>()
const remarkFormRef = ref<FormInstance>()
const currentId = ref(0)
const currentAction = ref('')
const availableDevices = ref<Device[]>([])
const selectedRows = ref<Reservation[]>([])
let refreshTimer: number | null = null

const queryForm = reactive({
  deviceName: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

const form = reactive<ReservationDTO>({
  deviceId: 0,
  startTime: '',
  endTime: '',
  purpose: '',
  remark: ''
})

const remarkForm = reactive({
  remark: ''
})

const rules: FormRules = {
  deviceId: [{ required: true, message: '请选择设备', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  purpose: [{ required: true, message: '请输入用途', trigger: 'blur' }]
}

const remarkRules: FormRules = {
  remark: [{ required: true, message: '请输入备注', trigger: 'blur' }]
}

const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
    CANCELLED: 'info',
    COMPLETED: 'primary'
  }
  return map[status] || ''
}

const loadAvailableDevices = async () => {
  try {
    const res = await getDeviceList({
      status: 'AVAILABLE',
      pageNum: 1,
      pageSize: 1000
    })
    availableDevices.value = res.data.records
  } catch (error) {
    console.error('获取可用设备失败:', error)
    ElMessage.error('获取可用设备失败')
  }
}

const handleQuery = async () => {
  try {
    const res = await getReservationList(queryForm)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error(error)
  }
}

const handleReset = () => {
  queryForm.deviceName = ''
  queryForm.status = ''
  queryForm.pageNum = 1
  handleQuery()
}

const handleAdd = async () => {
  await loadAvailableDevices()
  if (availableDevices.value.length === 0) {
    ElMessage.warning('当前没有可用的设备')
    return
  }
  dialogVisible.value = true
  formRef.value?.resetFields()
  
  const deviceId = route.query.deviceId as string
  const deviceName = route.query.deviceName as string
  
  if (deviceId && deviceName) {
    form.deviceId = parseInt(deviceId)
  } else {
    form.deviceId = 0
  }
  
  Object.assign(form, {
    startTime: '',
    endTime: '',
    purpose: '',
    remark: ''
  })
}

const handleApprove = (row: Reservation) => {
  currentId.value = row.id
  currentAction.value = 'approve'
  remarkDialogTitle.value = '通过预约'
  remarkForm.remark = ''
  remarkDialogVisible.value = true
}

const handleReject = (row: Reservation) => {
  currentId.value = row.id
  currentAction.value = 'reject'
  remarkDialogTitle.value = '拒绝预约'
  remarkForm.remark = ''
  remarkDialogVisible.value = true
}

const handleCancel = async (row: Reservation) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
      type: 'warning'
    })
    await cancelReservation(row.id)
    ElMessage.success('取消成功')
    handleQuery()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleComplete = async (row: Reservation) => {
  try {
    await ElMessageBox.confirm('确定要完成该预约吗？', '提示', {
      type: 'warning'
    })
    await completeReservation(row.id)
    ElMessage.success('完成成功')
    handleQuery()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleDelete = async (row: Reservation) => {
  try {
    await ElMessageBox.confirm('确定要删除该预约吗？', '提示', {
      type: 'warning'
    })
    await deleteReservation(row.id)
    ElMessage.success('删除成功')
    handleQuery()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await createReservation(form)
        ElMessage.success('创建成功')
        dialogVisible.value = false
        handleQuery()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

const handleRemarkSubmit = async () => {
  if (!remarkFormRef.value) return
  await remarkFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (currentAction.value === 'approve') {
          await approveReservation(currentId.value, remarkForm.remark)
          ElMessage.success('通过成功')
        } else if (currentAction.value === 'reject') {
          await rejectReservation(currentId.value, remarkForm.remark)
          ElMessage.success('拒绝成功')
        }
        remarkDialogVisible.value = false
        handleQuery()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

const handleSelectionChange = (selection: Reservation[]) => {
  selectedRows.value = selection
}

const handleBatchApprove = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要通过的预约')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要批量通过 ${selectedRows.value.length} 个预约吗？`, '提示', {
      type: 'warning'
    })
    
    const approveIds = selectedRows.value.map(row => row.id)
    await batchApprove(approveIds, [])
    ElMessage.success('批量通过成功')
    selectedRows.value = []
    handleQuery()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleBatchReject = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要拒绝的预约')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要批量拒绝 ${selectedRows.value.length} 个预约吗？`, '提示', {
      type: 'warning'
    })
    
    const rejectIds = selectedRows.value.map(row => row.id)
    await batchApprove([], rejectIds)
    ElMessage.success('批量拒绝成功')
    selectedRows.value = []
    handleQuery()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(async () => {
  handleQuery()
  
  const deviceId = route.query.deviceId as string
  const deviceName = route.query.deviceName as string
  
  if (deviceId && deviceName) {
    await loadAvailableDevices()
    if (availableDevices.value.length > 0) {
      dialogVisible.value = true
      formRef.value?.resetFields()
      form.deviceId = parseInt(deviceId)
      Object.assign(form, {
        startTime: '',
        endTime: '',
        purpose: '',
        remark: ''
      })
    } else {
      ElMessage.warning('当前没有可用的设备')
    }
  }
  
  refreshTimer = window.setInterval(() => {
    handleQuery()
  }, 30000)
})

onUnmounted(() => {
  // 组件卸载时清除定时器
  if (refreshTimer !== null) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
})
</script>

<style scoped>
.reservation-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-pagination {
  display: flex;
}
</style>
