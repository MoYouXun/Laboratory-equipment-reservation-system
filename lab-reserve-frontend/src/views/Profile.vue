<template>
  <div class="profile-container">
    <el-card>
      <template #header>
        <span>个人信息管理</span>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-form :model="userForm" :rules="userRules" ref="userFormRef" label-width="100px">
            <el-form-item label="用户名">
              <el-input v-model="userForm.username" disabled />
            </el-form-item>
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="userForm.realName" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="userForm.email" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="userForm.phone" />
            </el-form-item>
            <el-form-item label="角色">
              <el-tag :type="getRoleType(userForm.role)">
                {{ getRoleText(userForm.role) }}
              </el-tag>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateUser">更新信息</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="修改密码" name="password">
          <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdatePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useRouter } from 'vue-router'
import { getUserInfo, updateUser, updatePassword, type User } from '@/api/user'

const router = useRouter()
const activeTab = ref('basic')
const userFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()

const userForm = reactive<User>({
  id: 0,
  username: '',
  realName: '',
  email: '',
  phone: '',
  role: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const userRules: FormRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const passwordRules: FormRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const getRoleType = (role: string) => {
  const typeMap: Record<string, string> = {
    ADMIN: 'danger',
    USER: 'primary',
    MAINTAINER: 'warning'
  }
  return typeMap[role] || 'info'
}

const getRoleText = (role: string) => {
  const textMap: Record<string, string> = {
    ADMIN: '管理员',
    USER: '普通用户',
    MAINTAINER: '维修员'
  }
  return textMap[role] || role
}

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    Object.assign(userForm, res.data)
  } catch (error) {
    console.error(error)
    ElMessage.error('获取用户信息失败')
  }
}

const handleUpdateUser = async () => {
  if (!userFormRef.value) return
  await userFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await updateUser(userForm.id, {
          realName: userForm.realName,
          email: userForm.email,
          phone: userForm.phone
        })
        ElMessage.success('更新成功')
        localStorage.setItem('realName', userForm.realName)
        await loadUserInfo()
      } catch (error) {
        console.error(error)
        ElMessage.error('更新失败')
      }
    }
  })
}

const handleUpdatePassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await updatePassword(userForm.id, passwordForm.oldPassword, passwordForm.newPassword)
        ElMessage.success('修改密码成功，请重新登录')
        passwordFormRef.value?.resetFields()
        localStorage.removeItem('token')
        localStorage.removeItem('userId')
        localStorage.removeItem('username')
        localStorage.removeItem('realName')
        localStorage.removeItem('role')
        router.push('/login')
      } catch (error) {
        console.error(error)
        ElMessage.error('修改密码失败')
      }
    }
  })
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.el-form {
  max-width: 500px;
}
</style>
