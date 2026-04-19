<template>
  <div class="device-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备查看</span>
          <el-button v-if="isAdmin" type="primary" @click="handleAdd">添加设备</el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="设备名称">
          <el-input v-model="queryForm.name" placeholder="请输入设备名称" style="width: 200px" />
        </el-form-item>
        <el-form-item label="设备状态">
          <el-select v-model="queryForm.status" placeholder="全部" clearable style="width: 150px">
            <el-option label="全部" value="" />
            <el-option label="可用" value="AVAILABLE" />
            <el-option label="使用中" value="IN_USE" />
            <el-option label="维修中" value="MAINTENANCE" />
            <el-option label="不可用" value="UNAVAILABLE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-row :gutter="20">
        <el-col v-for="device in tableData" :key="device.id" :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
          <el-card class="device-card" shadow="hover">
            <div class="device-card-content">
              <div class="device-image">
                <el-image
                  v-if="device.imageUrl"
                  :src="getImageUrl(device.imageUrl)"
                  :preview-src-list="[getImageUrl(device.imageUrl)]"
                  :preview-teleported="true"
                  fit="cover"
                  @error="handleImageError"
                >
                  <template #error>
                    <div class="image-error">
                      <el-icon><Picture /></el-icon>
                      <span>加载失败</span>
                    </div>
                  </template>
                </el-image>
                <div v-else class="no-image">
                  <el-icon><Picture /></el-icon>
                  <span>无图片</span>
                </div>
              </div>
              
              <div class="device-info">
                <h3 class="device-name">{{ device.name }}</h3>
                <div class="info-item">
                  <span class="label">型号：</span>
                  <span class="value">{{ device.model }}</span>
                </div>
                <div class="info-item">
                  <span class="label">类别：</span>
                  <span class="value">{{ device.category }}</span>
                </div>
                <div class="info-item">
                  <span class="label">位置：</span>
                  <span class="value">{{ device.location }}</span>
                </div>
                <div class="info-item">
                  <span class="label">状态：</span>
                  <el-tag :type="getStatusType(device.status)" size="small">{{ device.statusDesc }}</el-tag>
                </div>
                <div class="info-item description">
                  <span class="label">描述：</span>
                  <span class="value">{{ device.description || '暂无描述' }}</span>
                </div>
              </div>
              
              <div class="device-actions">
                <el-button v-if="isAdmin" type="primary" size="small" @click="handleEdit(device)">编辑</el-button>
                <el-button v-if="isAdmin" type="danger" size="small" @click="handleDelete(device)">删除</el-button>
                <el-button v-if="isUser" type="success" size="small" @click="handleReserve(device)" :disabled="device.status !== 'AVAILABLE'">预约</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="设备名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入设备名称" />
        </el-form-item>
        <el-form-item label="型号" prop="model">
          <el-input v-model="form.model" placeholder="请输入设备型号" />
        </el-form-item>
        <el-form-item label="类别" prop="category">
          <el-input v-model="form.category" placeholder="请输入设备类别" />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入设备位置" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择设备状态">
            <el-option label="可用" value="AVAILABLE" />
            <el-option label="使用中" value="IN_USE" />
            <el-option label="维修中" value="MAINTENANCE" />
            <el-option label="不可用" value="UNAVAILABLE" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入设备描述" />
        </el-form-item>
        <el-form-item label="设备图片" prop="imageUrl">
          <el-upload
            class="avatar-uploader"
            :action="uploadUrl"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            :headers="uploadHeaders"
          >
            <img v-if="form.imageUrl" :src="getImageUrl(form.imageUrl)" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持jpg、png格式，文件大小不超过5MB</div>
        </el-form-item>
        <el-form-item label="购买日期" prop="purchaseDate">
          <el-date-picker
            v-model="form.purchaseDate"
            type="date"
            placeholder="请选择购买日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reserveDialogVisible" title="创建预约" width="600px">
      <el-form :model="reserveForm" :rules="reserveRules" ref="reserveFormRef" label-width="100px">
        <el-form-item label="设备">
          <el-input v-model="selectedDeviceName" disabled />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="reserveForm.startTime"
            type="datetime"
            placeholder="请选择开始时间"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="reserveForm.endTime"
            type="datetime"
            placeholder="请选择结束时间"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="用途" prop="purpose">
          <el-input v-model="reserveForm.purpose" type="textarea" :rows="3" placeholder="请输入用途" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="reserveForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reserveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReserveSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Picture } from '@element-plus/icons-vue'
import { getDeviceList, createDevice, updateDevice, deleteDevice, type Device, type DeviceDTO } from '@/api/device'
import { createReservation, type ReservationDTO } from '@/api/reservation'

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

const isUser = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'USER'
})

const tableData = ref<Device[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref<FormInstance>()
const isEdit = ref(false)
const currentId = ref(0)
let refreshTimer: number | null = null

const reserveDialogVisible = ref(false)
const reserveFormRef = ref<FormInstance>()
const reserveForm = reactive<ReservationDTO>({
  deviceId: 0,
  startTime: '',
  endTime: '',
  purpose: '',
  remark: ''
})
const selectedDeviceName = ref('')

const reserveRules: FormRules = {
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  purpose: [{ required: true, message: '请输入用途', trigger: 'blur' }]
}

const queryForm = reactive({
  name: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

const form = reactive<DeviceDTO>({
  name: '',
  model: '',
  category: '',
  location: '',
  status: 'AVAILABLE',
  description: '',
  imageUrl: '',
  purchaseDate: ''
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  model: [{ required: true, message: '请输入设备型号', trigger: 'blur' }],
  category: [{ required: true, message: '请输入设备类别', trigger: 'blur' }],
  location: [{ required: true, message: '请输入设备位置', trigger: 'blur' }],
  status: [{ required: true, message: '请选择设备状态', trigger: 'change' }]
}

const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    AVAILABLE: 'success',
    IN_USE: 'warning',
    MAINTENANCE: 'primary',
    UNAVAILABLE: 'danger'
  }
  return map[status] || ''
}

const handleQuery = async () => {
  try {
    const res = await getDeviceList(queryForm)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error(error)
  }
}

const handleReset = () => {
  queryForm.name = ''
  queryForm.status = ''
  queryForm.pageNum = 1
  handleQuery()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '添加设备'
  dialogVisible.value = true
  formRef.value?.resetFields()
  Object.assign(form, {
    name: '',
    model: '',
    category: '',
    location: '',
    status: 'AVAILABLE',
    description: '',
    purchaseDate: ''
  })
}

const handleEdit = (row: Device) => {
  isEdit.value = true
  dialogTitle.value = '编辑设备'
  dialogVisible.value = true
  currentId.value = row.id
  Object.assign(form, {
    name: row.name,
    model: row.model,
    category: row.category,
    location: row.location,
    status: row.status,
    description: row.description,
    imageUrl: row.imageUrl,
    purchaseDate: row.purchaseDate
  })
}

const handleDelete = async (row: Device) => {
  try {
    await ElMessageBox.confirm('确定要删除该设备吗？', '提示', {
      type: 'warning'
    })
    await deleteDevice(row.id)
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
        if (isEdit.value) {
          await updateDevice(currentId.value, form)
          ElMessage.success('更新成功')
        } else {
          await createDevice(form)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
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
    form.imageUrl = response.data.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

const handleImageError = () => {
  console.error('图片加载失败')
}

const handleReserve = (device: Device) => {
  if (device.status !== 'AVAILABLE') {
    ElMessage.warning('该设备当前不可预约')
    return
  }
  reserveForm.deviceId = device.id
  selectedDeviceName.value = device.name
  reserveForm.startTime = ''
  reserveForm.endTime = ''
  reserveForm.purpose = ''
  reserveForm.remark = ''
  reserveDialogVisible.value = true
}

const handleReserveSubmit = async () => {
  if (!reserveFormRef.value) return
  await reserveFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await createReservation(reserveForm)
        ElMessage.success('预约创建成功')
        reserveDialogVisible.value = false
        handleQuery()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

onMounted(() => {
  handleQuery()
  
  refreshTimer = window.setInterval(() => {
    handleQuery()
  }, 30000)
})

onUnmounted(() => {
  if (refreshTimer !== null) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
})
</script>

<style scoped>
.device-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.device-card {
  margin-bottom: 20px;
  transition: transform 0.3s;
}

.device-card:hover {
  transform: translateY(-5px);
}

.device-card-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.device-image {
  width: 100%;
  height: 200px;
  border-radius: 4px;
  overflow: hidden;
  background-color: #f5f5f5;
  margin-bottom: 15px;
}

.device-image :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.no-image {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #999;
  font-size: 12px;
}

.no-image .el-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.device-info {
  flex: 1;
  margin-bottom: 15px;
}

.device-name {
  font-size: 18px;
  font-weight: bold;
  margin: 0 0 15px 0;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  font-size: 14px;
}

.info-item .label {
  color: #909399;
  min-width: 50px;
  flex-shrink: 0;
}

.info-item .value {
  color: #606266;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.info-item.description {
  flex-direction: column;
  align-items: flex-start;
}

.info-item.description .value {
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.device-actions {
  display: flex;
  gap: 8px;
  justify-content: center;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
}

.device-actions .el-button {
  flex: 1;
}

.avatar-uploader {
  width: 150px;
  height: 150px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}

.avatar-uploader:hover {
  border-color: #409eff;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 150px;
  height: 150px;
  text-align: center;
  line-height: 150px;
}

.avatar {
  width: 150px;
  height: 150px;
  display: block;
  object-fit: cover;
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background-color: #f5f5f5;
  border-radius: 4px;
  color: #999;
  font-size: 12px;
}

.image-error .el-icon {
  font-size: 24px;
  margin-bottom: 5px;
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
