<template>
  <el-container class="layout-container">
    <el-aside width="200px">
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#545c64"
        text-color="#fff"
        active-text-color="#ffd04b"
      >
        <el-menu-item index="/device">
          <el-icon><Monitor /></el-icon>
          <span>{{ isAdmin ? '设备管理' : '设备查看' }}</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/reservation">
          <el-icon><Calendar /></el-icon>
          <span>预约管理</span>
        </el-menu-item>
        <el-menu-item v-if="isUser" index="/my-reservation">
          <el-icon><Calendar /></el-icon>
          <span>我的预约</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/usage-record">
          <el-icon><Document /></el-icon>
          <span>使用记录</span>
        </el-menu-item>
        <el-menu-item v-if="isUser" index="/my-usage-record">
          <el-icon><Document /></el-icon>
          <span>我的使用记录</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin || isMaintainer" index="/fault-report">
          <el-icon><Warning /></el-icon>
          <span>故障报修</span>
        </el-menu-item>
        <el-menu-item v-if="isUser" index="/my-fault-report">
          <el-icon><Warning /></el-icon>
          <span>我的报修</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/statistics">
          <el-icon><DataLine /></el-icon>
          <span>统计分析</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/user-manage">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><User /></el-icon>
          <span>个人信息</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header>
        <div class="header-content">
          <h3>实验室设备预约系统</h3>
          <div class="header-actions">
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ realName }} ({{ getRoleText(role) }})
            </span>
            <el-button type="primary" @click="handleLogout">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => route.path)
const isAdmin = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'ADMIN'
})
const isUser = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'USER'
})
const isMaintainer = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'MAINTAINER'
})
const realName = computed(() => localStorage.getItem('realName') || '')
const role = computed(() => localStorage.getItem('role') || '')

const getRoleText = (role: string) => {
  const textMap: Record<string, string> = {
    ADMIN: '管理员',
    USER: '普通用户',
    MAINTAINER: '维修员'
  }
  return textMap[role] || role
}

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('username')
  localStorage.removeItem('realName')
  localStorage.removeItem('role')
  ElMessage.success('退出成功')
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.el-aside {
  background-color: #545c64;
}

.el-header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.header-content h3 {
  margin: 0;
  color: #333;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

.el-main {
  background-color: #f5f5f5;
  padding: 20px;
}
</style>
