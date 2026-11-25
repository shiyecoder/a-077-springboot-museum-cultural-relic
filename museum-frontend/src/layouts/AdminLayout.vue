<template>
  <el-container class="admin-shell">
    <el-aside width="240px" class="admin-aside">
      <div class="admin-logo">
        <h2>MUSEUM ADMIN</h2>
      </div>
      <el-menu
          :default-active="activeMenu"
          router
          class="admin-menu"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>控制面板 Dashboard</span>
        </el-menu-item>
        <el-menu-item index="/admin/category">
          <el-icon><Folder /></el-icon>
          <span>类目管理 Category</span>
        </el-menu-item>
        <el-menu-item index="/admin/artifact">
          <el-icon><Box /></el-icon>
          <span>藏品管理 Artifacts</span>
        </el-menu-item>
        <el-menu-item index="/admin/maintenance">
          <el-icon><Tools /></el-icon>
          <span>维保记录 Maintenance</span>
        </el-menu-item>
        <el-menu-item index="/admin/user">
          <el-icon><User /></el-icon>
          <span>用户管理 Users</span>
        </el-menu-item>
        <el-menu-item index="/admin/banner">
          <el-icon><PictureFilled /></el-icon>
          <span>轮播图管理 Banners</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="admin-header">
        <div class="breadcrumb-area">
          后台管理系统 / {{ activeMenuName }}
        </div>
        <div class="admin-user">
          <el-button type="text" @click="$router.push('/home')">返回前台</el-button>
        </div>
      </el-header>
      <el-main class="admin-main">
        <div class="admin-content-inner">
          <router-view />
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { DataBoard, Folder, Tools, User, PictureFilled, Box } from '@element-plus/icons-vue'

const route = useRoute()
const activeMenu = computed(() => route.path)

const activeMenuName = computed(() => {
  const menuMap = {
    '/admin/dashboard': '控制面板',
    '/admin/artifact': '藏品管理',
    '/admin/category': '类目管理',
    '/admin/maintenance': '维保记录',
    '/admin/user': '用户管理',
    '/admin/banner': '轮播图管理'
  }
  return menuMap[route.path] || ''
})
</script>

<style scoped>
.admin-shell {
  min-height: 100vh;
  background-color: #f4f4f4;
}

.admin-aside {
  background-color: var(--museum-primary);
  border-right: none;
  display: flex;
  flex-direction: column;
}

.admin-logo {
  height: 80px;
  display: flex;
  align-items: center;
  padding: 0 24px;
  background-color: #000000;
}

.admin-logo h2 {
  color: var(--museum-accent);
  margin: 0;
  font-size: 18px;
  letter-spacing: 1px;
  font-weight: 800;
}

.admin-menu {
  border-right: none;
  background-color: transparent;
  padding: 16px 0;
}

.admin-menu :deep(.el-menu-item) {
  height: 56px;
  margin: 4px 12px;
  border-radius: var(--museum-border-radius-sm);
  color: #a0a0a0 !important;
  font-weight: 500;
}

.admin-menu :deep(.el-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.05) !important;
  color: #ffffff !important;
}

.admin-menu :deep(.el-menu-item.is-active) {
  background-color: var(--museum-accent) !important;
  color: var(--museum-primary) !important;
  font-weight: 700;
}

.admin-menu :deep(.el-menu-item .el-icon) {
  font-size: 18px;
  margin-right: 12px;
}

.admin-main {
  padding: 0 !important;
}

.admin-header {
  height: 64px;
  background-color: #ffffff;
  border-bottom: 1px solid #e0e0e0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
}

.breadcrumb-area {
  font-size: 14px;
  color: var(--museum-text-secondary);
}

.admin-content-inner {
  padding: 32px;
  max-width: 1400px;
  margin: 0 auto;
}
</style>




