<template>
  <el-card>
    <div class="toolbar">
      <span class="tip">提示：修改角色权限后，该角色用户下一次请求（或点击右上角“刷新我的权限”）立即生效。</span>
      <el-button v-if="userStore.hasPerm('role:create')" type="success" :icon="Plus" @click="openDialog()">
        新增角色
      </el-button>
    </div>

    <el-table v-loading="loading" :data="roles" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="code" label="角色编码" width="170" />
      <el-table-column prop="name" label="角色名称" width="140" />
      <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
      <el-table-column label="权限数量" width="100">
        <template #default="{ row }">{{ row.permissionIds?.length || 0 }}</template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="170" />
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button v-if="userStore.hasPerm('role:update')" link type="primary" @click="openDialog(row)">
            编辑
          </el-button>
          <el-button
            v-if="userStore.hasPerm('role:assign-permission')"
            link
            type="warning"
            @click="openPermission(row)"
          >
            分配权限
          </el-button>
          <el-button v-if="userStore.hasPerm('role:delete')" link type="danger" @click="handleDelete(row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑角色 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑角色' : '新增角色'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="角色编码" prop="code">
          <el-input v-model="form.code" placeholder="大写字母、数字、下划线，如 INSPECTOR" />
        </el-form-item>
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="form.name" placeholder="如 巡检员" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 分配权限 -->
    <el-dialog v-model="permVisible" :title="`分配权限 - ${currentRole?.name || ''}`" width="620px">
      <el-alert
        v-if="currentRole?.code === 'SUPER_ADMIN'"
        title="超级管理员拥有全部权限，不允许修改"
        type="warning"
        :closable="false"
        style="margin-bottom: 12px"
      />
      <div class="perm-toolbar">
        <el-button size="small" @click="checkAll">全选</el-button>
        <el-button size="small" @click="clearAll">清空</el-button>
        <span class="selected">已选 {{ selectedPermissionIds.length }} 项</span>
      </div>
      <el-checkbox-group v-model="selectedPermissionIds" class="perm-group">
        <el-checkbox
          v-for="permission in permissions"
          :key="permission.id"
          :value="permission.id"
          :disabled="currentRole?.code === 'SUPER_ADMIN'"
          class="perm-item"
        >
          {{ permission.name }}
          <span class="perm-code">{{ permission.code }}</span>
        </el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="permVisible = false">取消</el-button>
        <el-button
          type="primary"
          :disabled="currentRole?.code === 'SUPER_ADMIN'"
          :loading="saving"
          @click="handleAssignPermissions"
        >
          保存
        </el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  assignRolePermissions,
  createRole,
  deleteRole,
  listPermissions,
  listRoles,
  updateRole
} from '../api/role'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const roles = ref([])
const permissions = ref([])
const selectedPermissionIds = ref([])
const currentRole = ref(null)
const dialogVisible = ref(false)
const permVisible = ref(false)
const formRef = ref()

const form = reactive({ id: null, code: '', name: '', description: '' })

const rules = {
  code: [
    { required: true, message: '请输入角色编码', trigger: 'blur' },
    { pattern: /^[A-Z][A-Z0-9_]{2,30}$/, message: '大写字母开头，仅含大写字母/数字/下划线，3-31 位', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    roles.value = await listRoles()
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  Object.assign(form, {
    id: row?.id || null,
    code: row?.code || '',
    name: row?.name || '',
    description: row?.description || ''
  })
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = { code: form.code, name: form.name, description: form.description }
    if (form.id) {
      await updateRole(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await createRole(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function openPermission(row) {
  currentRole.value = row
  if (!permissions.value.length) {
    permissions.value = await listPermissions()
  }
  selectedPermissionIds.value = [...(row.permissionIds || [])]
  permVisible.value = true
}

function checkAll() {
  selectedPermissionIds.value = permissions.value.map((permission) => permission.id)
}

function clearAll() {
  selectedPermissionIds.value = []
}

async function handleAssignPermissions() {
  saving.value = true
  try {
    await assignRolePermissions(currentRole.value.id, selectedPermissionIds.value)
    ElMessage.success('权限已更新，相关用户下次请求立即生效')
    permVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除角色「${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteRole(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.tip {
  color: #909399;
  font-size: 13px;
}
.perm-toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}
.selected {
  color: #909399;
  font-size: 13px;
}
.perm-group {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 6px 12px;
  max-height: 380px;
  overflow-y: auto;
}
.perm-item {
  margin-right: 0;
}
.perm-code {
  color: #a8abb2;
  font-size: 12px;
  margin-left: 4px;
}
</style>
