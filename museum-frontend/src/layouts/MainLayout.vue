<template>
  <el-container class="main-shell">
    <el-header class="main-header">
      <div class="header-content">
        <div class="logo">
          <h2>文物管理系统</h2>
          <p class="logo-subtitle">Museum Collection Management</p>
        </div>
        <el-menu
            mode="horizontal"
            :default-active="activeMenu"
            router
            class="main-menu"
        >
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/artifact">文物浏览</el-menu-item>
          <el-menu-item v-if="userStore.isLogin" index="/workbench">预约记录</el-menu-item>
          <el-menu-item v-if="userStore.isLogin" index="/consultation">咨询维护</el-menu-item>
          <el-menu-item v-if="userStore.isAdmin" index="/admin/dashboard">管理后台</el-menu-item>
          <el-menu-item v-if="!userStore.isLogin" index="/login">登录</el-menu-item>
          <el-menu-item v-if="!userStore.isLogin" index="/register">注册</el-menu-item>
        </el-menu>
        <div class="user-info">
          <el-dropdown v-if="userStore.isLogin" @command="handleCommand">
            <span class="user-name">{{ userStore.userInfo?.username }}</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button v-else type="primary" plain @click="$router.push('/login')">登录</el-button>
        </div>
      </div>
    </el-header>
    <el-main class="main-content">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    userStore.logout()
    ElMessage.success('退出登录成功')
    router.push('/login')
  }
}
</script>

<style scoped>
.main-shell {
  min-height: 100vh;
  background-color: var(--museum-bg);
}

.main-header {
  height: 80px !important;
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 1000;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--museum-border-light);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.logo {
  display: flex;
  flex-direction: column;
  cursor: pointer;
}

.logo h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 800;
  letter-spacing: 2px;
  color: var(--museum-primary);
  text-transform: uppercase;
}

.logo-subtitle {
  margin: 0;
  font-size: 10px;
  color: var(--museum-accent);
  letter-spacing: 3px;
  text-transform: uppercase;
  font-weight: 600;
}

.main-menu {
  border-bottom: none;
  background-color: transparent;
  flex: 1;
  display: flex;
  justify-content: center;
}

.main-menu :deep(.el-menu-item) {
  height: 80px;
  line-height: 80px;
  font-size: 15px;
  font-weight: 500;
  color: var(--museum-text-secondary);
  border-bottom: 2px solid transparent !important;
  transition: all 0.3s;
}

.main-menu :deep(.el-menu-item:hover) {
  color: var(--museum-primary) !important;
  background-color: transparent !important;
}

.main-menu :deep(.el-menu-item.is-active) {
  color: var(--museum-primary) !important;
  border-bottom: 2px solid var(--museum-accent) !important;
  font-weight: 700;
  background-color: transparent !important;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-name {
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  color: var(--museum-text-primary);
  padding: 8px 16px;
  border-radius: var(--museum-border-radius-sm);
  transition: all 0.3s;
}

.user-name:hover {
  background-color: var(--museum-bg-dark);
}

.main-content {
  padding: 0 !important;
  min-height: calc(100vh - 80px);
}
</style>




