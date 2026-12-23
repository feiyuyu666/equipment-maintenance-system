import axios from 'axios'
import { ElMessage } from 'element-plus'

// 统一的 axios 实例：自动携带 JWT，统一处理后端 {code, message, data} 返回结构
const service = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器：从 localStorage 读取 Token 放入 Authorization 头
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('ems_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：成功时直接返回 data；401 清理登录态并跳转登录页
service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    const res = error.response?.data
    const status = error.response?.status
    ElMessage.error(res?.message || '网络异常，请检查后端服务是否启动')
    if (status === 401) {
      localStorage.removeItem('ems_token')
      localStorage.removeItem('ems_user')
      // 使用整页跳转，避免与 router/store 产生循环依赖
      if (!window.location.pathname.startsWith('/login')) {
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

export default service
