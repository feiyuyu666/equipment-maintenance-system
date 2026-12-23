<template>
  <div class="login-page">
    <el-card class="login-card">
      <div class="title">
        <h2>工业设备运维工单管理系统</h2>
        <p>Vue 3 + Spring Boot 3 + RBAC 权限管理</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            prefix-icon="Lock"
            show-password
            size="large"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="footer">
        <span>还没有账号？</span>
        <el-link type="primary" @click="$router.push('/register')">立即注册</el-link>
      </div>
      <el-divider>演示账号</el-divider>
      <div class="demo">
        <div>超级管理员：admin / admin123</div>
        <div>运维主管：manager / manager123</div>
        <div>维修工程师：tech / tech123</div>
        <div>设备操作员：operator / operator123</div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 登录：成功后按权限跳转到可访问的第一个页面
async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = await userStore.login(form)
    ElMessage.success(`欢迎回来，${data.user.nickname || data.user.username}`)
    router.push('/work-orders')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f3a5f 0%, #2c5f8a 50%, #4a90a4 100%);
}
.login-card {
  width: 420px;
  padding: 10px 20px 20px;
}
.title {
  text-align: center;
  margin-bottom: 20px;
}
.title h2 {
  margin: 0 0 8px;
  color: #1f3a5f;
}
.title p {
  margin: 0;
  color: #909399;
  font-size: 13px;
}
.footer {
  text-align: center;
  font-size: 14px;
}
.demo {
  font-size: 13px;
  color: #606266;
  line-height: 1.8;
}
</style>
