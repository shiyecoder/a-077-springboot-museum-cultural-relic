import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    // 处理文件下载等二进制响应
    if (response.data instanceof Blob) {
      return response.data
    }
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    if (error.response) {
      // 401未认证或403禁止访问（可能是token过期或无效），都跳转到登录页
      if (error.response.status === 401 || error.response.status === 403) {
        const message = error.response.data?.message || '未登录或登录已过期，请先登录'
        ElMessage.error(message)
        localStorage.removeItem('token')
        // 如果当前不在登录页，则跳转到登录页
        if (router.currentRoute.value.path !== '/login') {
          router.push('/login')
        }
      } else {
        ElMessage.error(error.response.data?.message || '请求失败')
      }
    } else {
      ElMessage.error('网络错误')
    }
    return Promise.reject(error)
  }
)

export default request










