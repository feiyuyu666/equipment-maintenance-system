import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue'), meta: { public: true } },
  { path: '/register', component: () => import('../views/Register.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/work-orders',
    children: [
      {
        path: 'work-orders',
        component: () => import('../views/WorkOrderList.vue'),
        meta: { title: '维修工单', perm: 'workorder:list' }
      },
      {
        path: 'devices',
        component: () => import('../views/DeviceList.vue'),
        meta: { title: '设备台账', perm: 'device:list' }
      },
      {
        path: 'users',
        component: () => import('../views/UserList.vue'),
        meta: { title: '用户管理', perm: 'user:list' }
      },
      {
        path: 'roles',
        component: () => import('../views/RoleList.vue'),
        meta: { title: '角色权限', perm: 'role:list' }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 读取本地缓存的当前用户权限，挑一个可访问的首页
function firstAccessiblePath() {
  const user = JSON.parse(localStorage.getItem('ems_user') || 'null')
  const permissions = user?.permissions || []
  if (permissions.includes('workorder:list')) return '/work-orders'
  if (permissions.includes('device:list')) return '/devices'
  if (permissions.includes('user:list')) return '/users'
  if (permissions.includes('role:list')) return '/roles'
  return '/login'
}

// 全局路由守卫：未登录跳登录页；无页面权限时提示并跳转
router.beforeEach((to) => {
  const token = localStorage.getItem('ems_token')
  if (!to.meta.public && !token) {
    return { path: '/login' }
  }
  if (to.meta.perm) {
    const user = JSON.parse(localStorage.getItem('ems_user') || 'null')
    const permissions = user?.permissions || []
    if (!permissions.includes(to.meta.perm)) {
      ElMessage.warning('当前账号没有访问该页面的权限')
      const fallback = firstAccessiblePath()
      return fallback === to.path ? { path: '/login' } : { path: fallback }
    }
  }
  return true
})

export default router
