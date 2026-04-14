import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('access_token') || '')
  const userInfo = ref<any>(null)

  // 登录
  const login = async (username: string, password: string) => {
    const res: any = await request.post('/auth/login', { username, password })
    token.value = res.data.accessToken
    userInfo.value = res.data
    localStorage.setItem('access_token', res.data.accessToken)
    localStorage.setItem('refresh_token', res.data.refreshToken)
    return res.data
  }

  // 注册
  const register = async (data: { username: string; password: string; email?: string }) => {
    const res: any = await request.post('/auth/register', data)
    return res.data
  }

  // 获取用户信息
  const getUserInfo = async () => {
    const res: any = await request.get('/user/info')
    userInfo.value = res.data
    return res.data
  }

  // 登出
  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('access_token')
    localStorage.removeItem('refresh_token')
  }

  return {
    token,
    userInfo,
    login,
    register,
    getUserInfo,
    logout
  }
})
