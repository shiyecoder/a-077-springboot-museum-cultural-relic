import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: '/home',
        name: 'Home',
        component: () => import('../views/Home.vue')
      },
      {
        path: '/artifact',
        name: 'ArtifactList',
        component: () => import('../views/ArtifactList.vue')
      },
      {
        path: '/artifact/:id',
        name: 'ArtifactDetail',
        component: () => import('../views/ArtifactDetail.vue')
      },
      {
        path: '/workbench',
        name: 'Workbench',
        component: () => import('../views/Workbench.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/consultation',
        name: 'MyConsultation',
        component: () => import('../views/MyConsultation.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: '/appointment',
        name: 'MyAppointment',
        redirect: '/workbench'
      },
      {
        path: '/profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue'),
        meta: { requiresAuth: true }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('../views/admin/Dashboard.vue')
      },
      {
        path: 'category',
        name: 'AdminCategory',
        component: () => import('../views/admin/CategoryManage.vue')
      },
      {
        path: 'maintenance',
        name: 'AdminMaintenance',
        component: () => import('../views/admin/MaintenanceManage.vue')
      },
      {
        path: 'user',
        name: 'AdminUser',
        component: () => import('../views/admin/UserManage.vue')
      },
      {
        path: 'artifact',
        name: 'AdminArtifact',
        component: () => import('../views/admin/ArtifactManage.vue')
      },
      {
        path: 'banner',
        name: 'AdminBanner',
        component: () => import('../views/admin/BannerManage.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  
  // 如果已登录但用户信息为空，尝试获取用户信息
  if (userStore.isLogin && !userStore.userInfo) {
    try {
      await userStore.fetchUserInfo()
    } catch (error) {
      console.error('获取用户信息失败', error)
    }
  }
  
  // 权限检查
  if (to.meta.requiresAuth && !userStore.isLogin) {
    next('/login')
  } else if (to.meta.requiresAdmin && !userStore.isAdmin) {
    // 如果不是管理员但访问管理页面，跳转到首页
    next('/home')
  } else {
    next()
  }
})

export default router


