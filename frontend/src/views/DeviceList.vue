<template>
  <el-card>
    <!-- 查询区 -->
    <el-form :inline="true" :model="query" class="search-form">
      <el-form-item label="关键字">
        <el-input v-model="query.keyword" placeholder="设备编号 / 名称" clearable @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px">
          <el-option v-for="(item, key) in DEVICE_STATUS" :key="key" :label="item.label" :value="key" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        <el-button
          v-if="userStore.hasPerm('device:create')"
          type="success"
          :icon="Plus"
          @click="openDialog()"
        >
          新增设备
        </el-button>
      </el-form-item>
    </el-form>

    <!-- 列表 -->
    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="deviceCode" label="设备编号" width="140" />
      <el-table-column prop="deviceName" label="设备名称" min-width="140" />
      <el-table-column prop="deviceType" label="设备类型" width="120" />
      <el-table-column prop="location" label="安装位置" min-width="140" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="DEVICE_STATUS[row.status]?.type || 'info'">
            {{ DEVICE_STATUS[row.status]?.label || row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
      <el-table-column prop="createdAt" label="创建时间" width="170" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="userStore.hasPerm('device:update')"
            type="primary"
            link
            @click="openDialog(row)"
          >
            编辑
          </el-button>
          <el-button
            v-if="userStore.hasPerm('device:delete')"
            type="danger"
            link
            @click="handleDelete(row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑设备' : '新增设备'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="设备编号" prop="deviceCode">
          <el-input v-model="form.deviceCode" placeholder="如 DEV-CNC-001" />
        </el-form-item>
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="form.deviceName" placeholder="如 数控机床 A" />
        </el-form-item>
        <el-form-item label="设备类型" prop="deviceType">
          <el-input v-model="form.deviceType" placeholder="如 数控机床" />
        </el-form-item>
        <el-form-item label="安装位置" prop="location">
          <el-input v-model="form.location" placeholder="如 一号车间 A 区" />
        </el-form-item>
        <el-form-item label="设备状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option v-for="(item, key) in DEVICE_STATUS" :key="key" :label="item.label" :value="key" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { createDevice, deleteDevice, pageDevices, updateDevice } from '../api/device'
import { useUserStore } from '../stores/user'
import { DEVICE_STATUS } from '../utils/constants'

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref()

const query = reactive({ page: 1, size: 10, keyword: '', status: '' })
const form = reactive({
  id: null,
  deviceCode: '',
  deviceName: '',
  deviceType: '',
  location: '',
  status: 'RUNNING',
  remark: ''
})

const rules = {
  deviceCode: [
    { required: true, message: '请输入设备编号', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9-]{3,30}$/, message: '只能包含字母、数字、短横线，3-30 位', trigger: 'blur' }
  ],
  deviceName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择设备状态', trigger: 'change' }]
}

// 加载设备分页列表（服务端分页 + 搜索）
async function load() {
  loading.value = true
  try {
    const data = await pageDevices(query)
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  load()
}

function resetQuery() {
  query.keyword = ''
  query.status = ''
  query.page = 1
  load()
}

function openDialog(row) {
  Object.assign(form, {
    id: row?.id || null,
    deviceCode: row?.deviceCode || '',
    deviceName: row?.deviceName || '',
    deviceType: row?.deviceType || '',
    location: row?.location || '',
    status: row?.status || 'RUNNING',
    remark: row?.remark || ''
  })
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = {
      deviceCode: form.deviceCode,
      deviceName: form.deviceName,
      deviceType: form.deviceType,
      location: form.location,
      status: form.status,
      remark: form.remark
    }
    if (form.id) {
      await updateDevice(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await createDevice(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除设备「${row.deviceName}」吗？`, '提示', { type: 'warning' })
  await deleteDevice(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.search-form {
  margin-bottom: 4px;
}
.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
