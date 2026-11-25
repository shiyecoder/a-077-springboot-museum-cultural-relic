import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// 端口与后端地址支持环境变量覆盖，避免多份代码同时启动时撞端口
const API_TARGET = process.env.VITE_API_TARGET || 'http://localhost:8080'
const PORT = Number(process.env.VITE_PORT) || 5173

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: PORT,
    proxy: {
      '/api': {
        target: API_TARGET,
        changeOrigin: true
      }
    }
  }
})












