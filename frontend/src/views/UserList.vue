<template>
  <el-card>
    <el-form :inline="true" :model="query" class="search-form">
      <el-form-item label="关键字">
        <el-input v-model="query.keyword" placeholder="用户名 / 昵称" clearable @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="query.roleCode" placeholder="全部" clearable style="width: 140px">
          <el-option
            v-for="role in roleOptions"
            :key="role.code"
            :label="role.name"
            :value="role.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        <el-button v-if="userStore.hasPerm('user:create')" type="success" :icon="Plus" @click="openCreate">
          新增用户
        </el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="用户名" width="130" />
      <el-table-column prop="nickname" label="昵称" width="120" />
      <el-table-column prop="email" label="邮箱" min-width="170" />
      <el-table-column label="角色" min-width="160">
        <template #default="{ row }">
          <el-tag v-for="role in row.roles" :key="role.id" size="small" class="role-tag">
            {{ role.name }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-switch
            :model-value="row.status === 1"
            :disabled="!userStore.hasPerm('user:update')"
            @change="(val) => toggleStatus(row, val)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="170" />
      <el-table-column label="操作" width="210" fixed="right">
        <template #default="{ row }">
          <el-button v-if="userStore.hasPerm('user:update')" link type="primary" @click="openEdit(row)">
            编辑
          </el-button>
          <el-button
            v-if="userStore.hasPerm('user:assign-role')"
            link
            type="warning"
            @click="openAssign(row)"
          >
            分配角色
          </el-button>
          <el-button v-if="userStore.hasPerm('user:delete')" link type="danger" @click="handleDelete(row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="query.page"
      v-model:page-size="query.size"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination"
      @size-change="load"
      @current-change="load"
    />

    <!-- 新增/编辑用户 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '新增用户'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="!!form.id" placeholder="字母、数字、下划线，3-20 位" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="6-32 位，含字母和数字" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="选填" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="选填" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="角色" prop="roleIds">
          <el-select v-model="form.roleIds" multiple placeholder="不选则默认设备操作员" style="width: 100%">
            <el-option v-for="role in roles" :key="role.id" :label="role.name" :value="role.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 分配角色 -->
    <el-dialog v-model="assignVisible" title="分配角色" width="460px">
      <el-form label-width="80px">
        <el-form-item label="用户">{{ assignUser?.nickname }}（{{ assignUser?.username }}）</el-form-item>
        <el-form-item label="角色">
          <el-select v-model="assignRoleIds" multiple style="width: 100%">
            <el-option v-for="role in roles" :key="role.id" :label="role.name" :value="role.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleAssign">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { assignUserRoles, createUser, deleteUser, pageUsers, updateUser } from '../api/user'
import { listRoles } from '../api/role'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const roles = ref([])
const roleOptions = ref([
  { code: 'SUPER_ADMIN', name: '超级管理员' },
  { code: 'OPS_MANAGER', name: '运维主管' },
  { code: 'TECHNICIAN', name: '维修工程师' },
  { code: 'OPERATOR', name: '设备操作员' }
])
const dialogVisible = ref(false)
const assignVisible = ref(false)
const assignUser = ref(null)
const assignRoleIds = ref([])
const formRef = ref()

const query = reactive({ page: 1, size: 10, keyword: '', status: null, roleCode: '' })
const form = reactive({
  id: null,
  username: '',
  password: '',
  nickname: '',
  email: '',
  status: 1,
  roleIds: []
})

const passwordPattern = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d!@#$%^&*._-]{6,32}$/

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_]{3,20}$/, message: '字母、数字、下划线，3-20 位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { pattern: passwordPattern, message: '密码 6-32 位，且必须包含字母和数字', trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const data = await pageUsers(query)
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

// 角色列表仅管理员有权限查询，失败时静默处理
async function loadRoles() {
  if (!userStore.hasPerm('role:list')) return
  roles.value = await listRoles()
}

function handleSearch() {
  query.page = 1
  load()
}

function resetQuery() {
  Object.assign(query, { page: 1, keyword: '', status: null, roleCode: '' })
  load()
}

async function openCreate() {
  await loadRoles()
  Object.assign(form, {
    id: null,
    username: '',
    password: '',
    nickname: '',
    email: '',
    status: 1,
    roleIds: []
  })
  dialogVisible.value = true
}

async function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    username: row.username,
    password: '',
    nickname: row.nickname,
    email: row.email,
    status: row.status,
    roleIds: []
  })
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await updateUser(form.id, {
        nickname: form.nickname,
        email: form.email,
        status: form.status
      })
      ElMessage.success('修改成功')
    } else {
      await createUser({
        username: form.username,
        password: form.password,
        nickname: form.nickname,
        email: form.email,
        status: form.status,
        roleIds: form.roleIds
      })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row, enabled) {
  await updateUser(row.id, { status: enabled ? 1 : 0 })
  ElMessage.success('状态已更新')
  load()
}

async function openAssign(row) {
  await loadRoles()
  assignUser.value = row
  assignRoleIds.value = row.roles.map((role) => role.id)
  assignVisible.value = true
}

async function handleAssign() {
  saving.value = true
  try {
    await assignUserRoles(assignUser.value.id, assignRoleIds.value)
    ElMessage.success('分配角色成功')
    assignVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除用户「${row.username}」吗？`, '提示', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(() => {
  load()
  loadRoles()
})
</script>

<style scoped>
.search-form {
  margin-bottom: 4px;
}
.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
.role-tag {
  margin-right: 6px;
}
</style>
