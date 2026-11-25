import { defineStore } from 'pinia'
import { getUserInfo } from '../api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null,
    token: localStorage.getItem('token') || ''
  }),
  
  getters: {
    isLogin: (state) => !!state.token,
    isAdmin: (state) => state.userInfo?.roleCode === 'ROLE_ADMIN'
  },
  
  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },
    
    setUserInfo(userInfo) {
      this.userInfo = userInfo
    },
    
    async fetchUserInfo() {
      try {
        const res = await getUserInfo()
        this.setUserInfo(res.data)
        return res.data
      } catch (error) {
        console.error('获取用户信息失败', error)
        return null
      }
    },
    
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
    }
  }
})












