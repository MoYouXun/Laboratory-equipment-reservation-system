<template>
  <div class="usage-record-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>使用记录</span>
          <el-button type="primary" @click="handleAdd">创建使用记录</el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="设备名称">
          <el-input v-model="queryForm.deviceName" placeholder="请输入设备名称" style="width: 200px" />
        </el-form-item>
        <el-form-item label="使用状态">
          <el-select v-model="queryForm.status" placeholder="全部" clearable style="width: 150px">
            <el-option label="全部" value="" />
            <el-option label="使用中" value="IN_PROGRESS" />
            <el-option label="已结束" value="COMPLETED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="startTime" label="开始时间" />
        <el-table-column prop="endTime" label="结束时间" />
        <el-table-column prop="duration" label="使用时长（分钟）" />
        <el-table-column prop="statusDesc" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button v-if="row.status === 'IN_PROGRESS'" type="primary" size="small" @click="handleEnd(row)">结束使用</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryForm.pageNum"
        v-model:page-size="queryForm.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" title="创建使用记录" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="预约ID" prop="reservationId">
          <el-input v-model="form.reservationId" type="number" placeholder="请输入预约ID" />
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { getUsageRecordList, createUsageRecord, endUsageRecord, deleteUsageRecord, type UsageRecord, type UsageRecordDTO } from '@/api/usage-record'

const tableData = ref<UsageRecord[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
let refreshTimer: number | null = null

const queryForm = reactive({
  deviceName: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

const form = reactive<UsageRecordDTO>({
  reservationId: 0,
  remark: ''
})

const rules: FormRules = {
  reservationId: [{ required: true, message: '请输入预约ID', trigger: 'blur' }]
}

const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    IN_PROGRESS: 'warning',
    COMPLETED: 'success'
  }
  return map[status] || ''
}

const handleQuery = async () => {
  try {
    const res = await getUsageRecordList(queryForm)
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

const handleAdd = () => {
  dialogVisible.value = true
  formRef.value?.resetFields()
  Object.assign(form, {
    reservationId: 0,
    remark: ''
  })
}

const handleEnd = async (row: UsageRecord) => {
  try {
    await ElMessageBox.confirm('确定要结束使用吗？', '提示', {
      type: 'warning'
    })
    await endUsageRecord(row.id)
    ElMessage.success('结束成功')
    handleQuery()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleDelete = async (row: UsageRecord) => {
  try {
    await ElMessageBox.confirm('确定要删除该记录吗？', '提示', {
      type: 'warning'
    })
    await deleteUsageRecord(row.id)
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
        await createUsageRecord(form)
        ElMessage.success('创建成功')
        dialogVisible.value = false
        handleQuery()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

onMounted(() => {
  handleQuery()
  
  // 每30秒自动刷新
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
.usage-record-container {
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
