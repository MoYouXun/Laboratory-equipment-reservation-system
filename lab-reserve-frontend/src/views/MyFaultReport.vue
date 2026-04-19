<template>
  <div class="my-fault-report-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的报修</span>
          <el-button type="primary" @click="handleCreate">提交报修</el-button>
        </div>
      </template>
      
      <div class="search-bar">
        <el-form :inline="true" :model="queryForm">
          <el-form-item label="状态">
            <el-select v-model="queryForm.status" placeholder="请选择状态" clearable style="width: 200px">
              <el-option label="全部" value="" />
              <el-option label="待处理" value="PENDING" />
              <el-option label="处理中" value="PROCESSING" />
              <el-option label="已完成" value="COMPLETED" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" border style="width: 100%">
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
        <el-table-column prop="deviceName" label="设备名称" width="150" />
        <el-table-column prop="faultType" label="故障类型" width="120" />
        <el-table-column prop="description" label="故障描述" />
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handler" label="处理人" width="100" />
        <el-table-column prop="handleTime" label="处理时间" width="180" />
        <el-table-column prop="handleRemark" label="处理说明" />
      </el-table>

      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" title="提交报修" width="600px">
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
          <el-select v-model="form.faultType" placeholder="请选择故障类型" style="width: 100%">
            <el-option label="硬件故障" value="HARDWARE" />
            <el-option label="软件故障" value="SOFTWARE" />
            <el-option label="网络故障" value="NETWORK" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="故障描述" prop="faultDesc">
          <el-input
            v-model="form.faultDesc"
            type="textarea"
            placeholder="请详细描述故障情况"
            :rows="4"
          />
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Picture } from '@element-plus/icons-vue'
import { getFaultReportList, createFaultReport, type FaultReport, type FaultReportDTO } from '../api/fault-report'
import { getDeviceList, type Device } from '../api/device'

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

const tableData = ref<FaultReport[]>([])
const dialogVisible = ref(false)
const formRef = ref()
const fileList = ref<any[]>([])
const allDevices = ref<Device[]>([])
let refreshTimer: number | null = null

const queryForm = reactive({
  status: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive<FaultReportDTO>({
  userId: Number(localStorage.getItem('userId')) || 0,
  deviceId: 0,
  faultType: '',
  faultDesc: '',
  faultImages: []
})

const rules = {
  deviceId: [{ required: true, message: '请选择设备', trigger: 'change' }],
  faultType: [{ required: true, message: '请选择故障类型', trigger: 'change' }],
  faultDesc: [{ required: true, message: '请输入故障描述', trigger: 'blur' }]
}

const getStatusType = (status: string) => {
  const typeMap: Record<string, any> = {
    PENDING: 'warning',
    PROCESSING: 'primary',
    COMPLETED: 'success'
  }
  return typeMap[status] || ''
}

const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    PENDING: '待处理',
    PROCESSING: '处理中',
    COMPLETED: '已完成'
  }
  return textMap[status] || status
}

const loadData = async () => {
  try {
    const response = await getFaultReportList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      status: queryForm.status
    })
    tableData.value = response.data.records.map((item: any) => ({
      ...item,
      deviceName: item.deviceName || ''
    }))
    pagination.total = response.data.total
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '加载数据失败')
  }
}

const loadAllDevices = async () => {
  try {
    const response = await getDeviceList({
      pageNum: 1,
      pageSize: 1000
    })
    allDevices.value = response.data.records
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '加载设备列表失败')
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryForm.status = ''
  pagination.pageNum = 1
  loadData()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  loadData()
}

const handleCurrentChange = (page: number) => {
  pagination.pageNum = page
  loadData()
}

const handleCreate = () => {
  dialogVisible.value = true
  fileList.value = []
  loadAllDevices()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      form.faultImages = fileList.value.map(file => file.response?.data?.url || file.url).filter(url => url)
      try {
        await createFaultReport(form)
        ElMessage.success('报修提交成功')
        dialogVisible.value = false
        Object.assign(form, {
          userId: Number(localStorage.getItem('userId')) || 0,
          deviceId: 0,
          faultType: '',
          faultDesc: '',
          faultImages: []
        })
        loadData()
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || '提交报修失败')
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
  loadData()
  
  // 每30秒自动刷新
  refreshTimer = window.setInterval(() => {
    loadData()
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
.my-fault-report-container {
  padding: 20px;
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  margin-bottom: 20px;
}
</style>
