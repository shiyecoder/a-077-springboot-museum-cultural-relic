<template>
  <div class="login-container">
    <el-card class="login-card">
      <div class="login-header">
        <h2>用户登录</h2>
        <p>Museum Collection System</p>
      </div>
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef" label-position="top" class="login-form">
        <el-form-item label="用户名 / 邮箱" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入您的账号" size="large" />
        </el-form-item>
        <el-form-item label="安全密码" prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入您的密码" size="large" show-password />
        </el-form-item>
        <div style="margin-top: 32px">
          <el-button type="primary" @click="handleLogin" :loading="loading" size="large" style="width: 100%">
            立即登录
          </el-button>
        </div>
        <div class="login-footer">
          还没有账号？
          <el-link type="primary" :underline="false" @click="$router.push('/register')">点击注册</el-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/auth'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)
const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await login(loginForm)
        userStore.setToken(res.data.token)
        // 获取用户信息
        await userStore.fetchUserInfo()
        ElMessage.success('登录成功')
        // 根据角色跳转
        if (userStore.isAdmin) {
          router.push('/admin/dashboard')
        } else {
          router.push('/home')
        }
      } catch (error) {
        ElMessage.error(error.message || '登录失败')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: var(--museum-primary);
  background-image: linear-gradient(rgba(0,0,0,0.6), rgba(0,0,0,0.6)), url('https://images.unsplash.com/photo-1566127444979-b3d2b654e3d7?auto=format&fit=crop&q=80&w=2000');
  background-size: cover;
  background-position: center;
  padding: 24px;
}

.login-card {
  width: 440px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.95) !important;
  backdrop-filter: blur(10px);
  border: none !important;
  box-shadow: var(--museum-shadow-xl) !important;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-header h2 {
  font-size: 28px;
  font-weight: 800;
  color: var(--museum-primary);
  letter-spacing: 2px;
  margin-bottom: 8px;
}

.login-header p {
  font-size: 14px;
  color: var(--museum-accent);
  text-transform: uppercase;
  letter-spacing: 1px;
  font-weight: 600;
}

.login-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: var(--museum-text-secondary);
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: var(--museum-text-light);
}

.login-footer :deep(.el-link) {
  font-weight: 600;
}
</style>


