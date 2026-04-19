<template>
  <div class="fault-report-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>故障报修</span>
          <el-button type="primary" @click="handleAdd">创建故障报修</el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="设备名称">
          <el-input v-model="queryForm.deviceName" placeholder="请输入设备名称" style="width: 200px" />
        </el-form-item>
        <el-form-item label="故障状态">
          <el-select v-model="queryForm.status" placeholder="全部" clearable style="width: 150px">
            <el-option label="全部" value="" />
            <el-option label="待处理" value="PENDING" />
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="故障图片" width="120">
          <template #default="{ row }">
            <div v-if="row.faultImages" class="fault-images">
              <el-image
                v-for="(img, index) in getFaultImages(row.faultImages)"
                :key="index"
                :src="getImageUrl(img)"
                :preview-src-list="getFaultImages(row.faultImages).map((url: string) => getImageUrl(url))"
                :preview-teleported="true"
                :initial-index="index"
                fit="cover"
                style="width: 60px; height: 60px; border-radius: 4px; margin: 2px"
                @error="handleImageError"
              >
                <template #error>
                  <div class="image-error-small">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            <span v-else style="color: #999; font-size: 12px">无图片</span>
          </template>
        </el-table-column>
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="faultType" label="故障类型" />
        <el-table-column prop="faultDesc" label="故障描述" show-overflow-tooltip />
        <el-table-column prop="statusDesc" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handleRemark" label="处理说明" show-overflow-tooltip />
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button v-if="canAcceptOrHandle && row.status === 'PENDING'" type="primary" size="small" @click="handleAccept(row)">接单</el-button>
            <el-button v-if="canAcceptOrHandle && row.status === 'PROCESSING'" type="success" size="small" @click="handleHandle(row)">处理</el-button>
            <el-button v-if="isAdmin" type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" title="创建故障报修" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="设备" prop="deviceId">
          <el-select v-model="form.deviceId" placeholder="请选择设备" style="width: 100%">
            <el-option
              v-for="device in allDevices"
              :key="device.id"
              :label="`${device.name} - ${device.statusDesc}`"
              :value="device.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="故障类型" prop="faultType">
          <el-input v-model="form.faultType" placeholder="请输入故障类型" />
        </el-form-item>
        <el-form-item label="故障描述" prop="faultDesc">
          <el-input v-model="form.faultDesc" type="textarea" :rows="4" placeholder="请输入故障描述" />
        </el-form-item>
        <el-form-item label="故障图片">
          <el-upload
            v-model:file-list="fileList"
            :action="uploadUrl"
            :headers="uploadHeaders"
            list-type="picture-card"
            :on-success="handleUploadSuccess"
            :on-remove="handleRemove"
            :before-upload="beforeUpload"
            :limit="5"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持jpg、png格式，文件大小不超过5MB，最多上传5张图片</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="handleDialogVisible" title="处理故障" width="500px">
      <el-form :model="handleForm" :rules="handleRules" ref="handleFormRef" label-width="100px">
        <el-form-item label="处理说明" prop="handleRemark">
          <el-input v-model="handleForm.handleRemark" type="textarea" :rows="4" placeholder="请输入处理说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleHandleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Picture } from '@element-plus/icons-vue'
import { getFaultReportList, createFaultReport, acceptFaultReport, handleFaultReport, deleteFaultReport, type FaultReport, type FaultReportDTO } from '@/api/fault-report'
import { getDeviceList, type Device } from '@/api/device'

const uploadUrl = '/api/file/upload'
const uploadHeaders = {
  Authorization: 'Bearer ' + localStorage.getItem('token')
}

const getImageUrl = (url: string) => {
  if (!url) return ''
  if (url.startsWith('http')) {
    return url
  }
  return '/api' + url
}

const isAdmin = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'ADMIN'
})

const isMaintainer = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'MAINTAINER'
})

const canAcceptOrHandle = computed(() => {
  return isAdmin.value || isMaintainer.value
})

const tableData = ref<FaultReport[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const handleDialogVisible = ref(false)
const formRef = ref<FormInstance>()
const handleFormRef = ref<FormInstance>()
const currentId = ref(0)
const fileList = ref<any[]>([])
const allDevices = ref<Device[]>([])
let refreshTimer: number | null = null

const queryForm = reactive({
  deviceName: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

const form = reactive<FaultReportDTO>({
  userId: 1,
  deviceId: 0,
  faultType: '',
  faultDesc: '',
  faultImages: []
})

const handleForm = reactive({
  handleRemark: ''
})

const rules: FormRules = {
  deviceId: [{ required: true, message: '请选择设备', trigger: 'change' }],
  faultType: [{ required: true, message: '请输入故障类型', trigger: 'blur' }],
  faultDesc: [{ required: true, message: '请输入故障描述', trigger: 'blur' }]
}

const handleRules: FormRules = {
  handleRemark: [{ required: true, message: '请输入处理说明', trigger: 'blur' }]
}

const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    PENDING: 'warning',
    PROCESSING: 'primary',
    COMPLETED: 'success'
  }
  return map[status] || ''
}

const loadAllDevices = async () => {
  try {
    const res = await getDeviceList({
      pageNum: 1,
      pageSize: 1000
    })
    allDevices.value = res.data.records
  } catch (error) {
    console.error('获取设备列表失败:', error)
    ElMessage.error('获取设备列表失败')
  }
}

const handleQuery = async () => {
  try {
    const res = await getFaultReportList(queryForm)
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
  await loadAllDevices()
  if (allDevices.value.length === 0) {
    ElMessage.warning('当前没有设备')
    return
  }
  dialogVisible.value = true
  formRef.value?.resetFields()
  fileList.value = []
  Object.assign(form, {
    userId: 1,
    deviceId: 0,
    faultType: '',
    faultDesc: '',
    faultImages: []
  })
}

const handleAccept = async (row: FaultReport) => {
  try {
    await acceptFaultReport(row.id, 2)
    ElMessage.success('接单成功')
    handleQuery()
  } catch (error) {
    console.error(error)
  }
}

const handleHandle = (row: FaultReport) => {
  currentId.value = row.id
  handleForm.handleRemark = ''
  handleDialogVisible.value = true
}

const handleDelete = async (row: FaultReport) => {
  try {
    await ElMessageBox.confirm('确定要删除该故障吗？', '提示', {
      type: 'warning'
    })
    await deleteFaultReport(row.id)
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
      form.faultImages = fileList.value.map(file => file.response?.data?.url || file.url).filter(url => url)
      try {
        await createFaultReport(form)
        ElMessage.success('创建成功')
        dialogVisible.value = false
        handleQuery()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

const handleHandleSubmit = async () => {
  if (!handleFormRef.value) return
  await handleFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await handleFaultReport(currentId.value, handleForm.handleRemark)
        ElMessage.success('处理成功')
        handleDialogVisible.value = false
        handleQuery()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

const beforeUpload = (file: File) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传JPG/PNG格式的图片!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB!')
    return false
  }
  return true
}

const handleUploadSuccess = (response: any) => {
  if (response.code === 200) {
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

const handleRemove = (file: any) => {
  const index = fileList.value.indexOf(file)
  if (index !== -1) {
    fileList.value.splice(index, 1)
  }
}

const getFaultImages = (faultImages: string) => {
  if (!faultImages) return []
  try {
    return JSON.parse(faultImages)
  } catch {
    return []
  }
}

const handleImageError = () => {
  console.error('图片加载失败')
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
.fault-report-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.fault-images {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.image-error-small {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 60px;
  height: 60px;
  background-color: #f5f5f5;
  border-radius: 4px;
  color: #999;
  font-size: 12px;
}

.image-error-small .el-icon {
  font-size: 20px;
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

:deep(.el-image-viewer__wrapper) {
  z-index: 9999 !important;
}

:deep(.el-image-viewer__mask) {
  z-index: 9998 !important;
  background-color: rgba(0, 0, 0, 0.8) !important;
}

:deep(.el-image-viewer__canvas) {
  z-index: 9997 !important;
}

.el-pagination {
  display: flex;
}
</style>
