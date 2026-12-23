import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi, logout as logoutApi, getMe } from '../api/auth'

// 登录用户状态：token 与用户信息持久化到 localStorage，刷新页面不丢失
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('ems_token') || '',
    user: JSON.parse(localStorage.getItem('ems_user') || 'null')
  }),
  getters: {
    isLogin: (state) => !!state.token,
    roles: (state) => state.user?.roles || [],
    permissions: (state) => state.user?.permissions || [],
    // 判断是否拥有某个权限编码
    hasPerm: (state) => (code) => (state.user?.permissions || []).includes(code)
  },
  actions: {
    saveLoginData(data) {
      this.token = data.token
      this.user = data.user
      localStorage.setItem('ems_token', data.token)
      localStorage.setItem('ems_user', JSON.stringify(data.user))
    },
    async login(form) {
      const data = await loginApi(form)
      this.saveLoginData(data)
      return data
    },
    async register(form) {
      const data = await registerApi(form)
      this.saveLoginData(data)
      return data
    },
    // 刷新当前用户权限（管理员修改权限后手动刷新即可生效）
    async refreshMe() {
      const data = await getMe()
      this.user = data
      localStorage.setItem('ems_user', JSON.stringify(data))
      return data
    },
    async logout() {
      try {
        await logoutApi()
      } finally {
        this.clear()
      }
    },
    clear() {
      this.token = ''
      this.user = null
      localStorage.removeItem('ems_token')
      localStorage.removeItem('ems_user')
    }
  }
})
