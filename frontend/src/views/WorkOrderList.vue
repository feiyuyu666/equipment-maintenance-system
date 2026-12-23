<template>
  <el-card>
    <!-- 查询区 -->
    <el-form :inline="true" :model="query" class="search-form">
      <el-form-item label="关键字">
        <el-input v-model="query.keyword" placeholder="工单号 / 标题 / 设备" clearable @keyup.enter="handleSearch" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width: 130px">
          <el-option v-for="(item, key) in WORK_ORDER_STATUS" :key="key" :label="item.label" :value="key" />
        </el-select>
      </el-form-item>
      <el-form-item label="优先级">
        <el-select v-model="query.priority" placeholder="全部" clearable style="width: 110px">
          <el-option v-for="(item, key) in WORK_ORDER_PRIORITY" :key="key" :label="item.label" :value="key" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        <el-button
          v-if="userStore.hasPerm('workorder:create')"
          type="success"
          :icon="Plus"
          @click="openCreate"
        >
          新建工单
        </el-button>
      </el-form-item>
    </el-form>

    <!-- 工单列表 -->
    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="orderNo" label="工单号" width="165" />
      <el-table-column label="设备" min-width="140">
        <template #default="{ row }">{{ row.deviceName }}（{{ row.deviceCode }}）</template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="170" show-overflow-tooltip />
      <el-table-column label="优先级" width="85">
        <template #default="{ row }">
          <el-tag :type="WORK_ORDER_PRIORITY[row.priority]?.type || 'info'" effect="plain">
            {{ WORK_ORDER_PRIORITY[row.priority]?.label || row.priority }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="WORK_ORDER_STATUS[row.status]?.type || 'info'">
            {{ WORK_ORDER_STATUS[row.status]?.label || row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdByName" label="报修人" width="100" />
      <el-table-column prop="assignedToName" label="维修工程师" width="110" />
      <el-table-column prop="createdAt" label="创建时间" width="170" />
      <el-table-column label="操作" width="300" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <el-button v-if="canEdit(row)" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="can(row, 'submit')" link type="success" @click="handleSubmit(row)">提交</el-button>
          <el-button v-if="can(row, 'resubmit')" link type="success" @click="handleResubmit(row)">重新提交</el-button>
          <el-button v-if="can(row, 'approve')" link type="success" @click="openAction(row, 'approve')">通过</el-button>
          <el-button v-if="can(row, 'reject')" link type="danger" @click="openAction(row, 'reject')">驳回</el-button>
          <el-button v-if="can(row, 'assign')" link type="primary" @click="openAction(row, 'assign')">指派</el-button>
          <el-button v-if="can(row, 'start')" link type="warning" @click="handleStart(row)">接单</el-button>
          <el-button v-if="can(row, 'complete')" link type="success" @click="openAction(row, 'complete')">完成</el-button>
          <el-button v-if="can(row, 'close')" link type="info" @click="handleClose(row)">关闭</el-button>
          <el-button v-if="canDelete(row)" link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <!-- 新建/编辑工单 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑工单' : '新建工单'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="设备" prop="deviceId">
          <el-select v-model="form.deviceId" placeholder="请选择设备" filterable style="width: 100%">
            <el-option
              v-for="device in devices"
              :key="device.id"
              :label="`${device.deviceName}（${device.deviceCode}）`"
              :value="device.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="60" show-word-limit placeholder="简要描述故障现象" />
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-radio-group v-model="form.priority">
            <el-radio v-for="(item, key) in WORK_ORDER_PRIORITY" :key="key" :value="key">
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="故障描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 工单详情抽屉 -->
    <el-drawer v-model="detailVisible" title="工单详情" size="520px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="工单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="设备">{{ detail.deviceName }}（{{ detail.deviceCode }}）</el-descriptions-item>
        <el-descriptions-item label="标题">{{ detail.title }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="WORK_ORDER_STATUS[detail.status]?.type || 'info'">
            {{ WORK_ORDER_STATUS[detail.status]?.label || detail.status }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="优先级">
          {{ WORK_ORDER_PRIORITY[detail.priority]?.label || detail.priority }}
        </el-descriptions-item>
        <el-descriptions-item label="报修人">{{ detail.createdByName }}</el-descriptions-item>
        <el-descriptions-item label="维修工程师">{{ detail.assignedToName || '未指派' }}</el-descriptions-item>
        <el-descriptions-item label="故障描述">{{ detail.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="维修结果">{{ detail.result || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createdAt }}</el-descriptions-item>
      </el-descriptions>

      <h4 style="margin: 20px 0 12px">流转记录</h4>
      <el-timeline>
        <el-timeline-item
          v-for="log in logs"
          :key="log.id"
          :timestamp="log.createdAt"
          :type="WORK_ORDER_STATUS[log.toStatus]?.type === 'primary' ? 'primary' : WORK_ORDER_STATUS[log.toStatus]?.type || 'info'"
        >
          <div>
            <strong>{{ WORK_ORDER_ACTION[log.action] || log.action }}</strong>
            <span v-if="log.fromStatus" class="log-status">
              （{{ WORK_ORDER_STATUS[log.fromStatus]?.label }} → {{ WORK_ORDER_STATUS[log.toStatus]?.label }}）
            </span>
          </div>
          <div class="log-remark">
            操作人：{{ log.operatorName }} <span v-if="log.remark">｜{{ log.remark }}</span>
          </div>
        </el-timeline-item>
      </el-timeline>
    </el-drawer>

    <!-- 审批/驳回/指派/完成 弹窗 -->
    <el-dialog v-model="action.visible" :title="action.title" width="480px">
      <el-form label-width="90px">
        <el-form-item v-if="action.type === 'assign'" label="维修工程师">
          <el-select v-model="action.technicianId" placeholder="请选择维修工程师" style="width: 100%">
            <el-option
              v-for="user in technicians"
              :key="user.id"
              :label="`${user.nickname}（${user.username}）`"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="action.type === 'complete'" label="维修结果">
          <el-input v-model="action.result" type="textarea" :rows="3" placeholder="请填写维修处理结果" />
        </el-form-item>
        <el-form-item v-else label="备注">
          <el-input v-model="action.remark" type="textarea" :rows="3" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="action.visible = false">取消</el-button>
        <el-button type="primary" :loading="action.loading" @click="confirmAction">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import {
  approveWorkOrder,
  assignWorkOrder,
  closeWorkOrder,
  completeWorkOrder,
  createWorkOrder,
  deleteWorkOrder,
  getWorkOrderLogs,
  pageWorkOrders,
  rejectWorkOrder,
  resubmitWorkOrder,
  startWorkOrder,
  submitWorkOrder,
  updateWorkOrder
} from '../api/workOrder'
import { pageDevices } from '../api/device'
import { pageUsers } from '../api/user'
import { useUserStore } from '../stores/user'
import {
  STATUS_ACTIONS,
  WORK_ORDER_ACTION,
  WORK_ORDER_PRIORITY,
  WORK_ORDER_STATUS
} from '../utils/constants'

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const devices = ref([])
const technicians = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detail = ref({})
const logs = ref([])
const formRef = ref()

const query = reactive({ page: 1, size: 10, keyword: '', status: '', priority: '' })
const form = reactive({ id: null, deviceId: null, title: '', description: '', priority: 'MEDIUM' })
const action = reactive({
  visible: false,
  type: '',
  title: '',
  order: null,
  remark: '',
  result: '',
  technicianId: null,
  loading: false
})

const rules = {
  deviceId: [{ required: true, message: '请选择设备', trigger: 'change' }],
  title: [{ required: true, message: '请输入工单标题', trigger: 'blur' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }]
}

// 每个动作对应的权限编码（与后端保持一致）
const ACTION_PERMISSION = {
  submit: 'workorder:submit',
  resubmit: 'workorder:submit',
  approve: 'workorder:approve',
  reject: 'workorder:approve',
  assign: 'workorder:assign',
  start: 'workorder:process',
  complete: 'workorder:complete',
  close: 'workorder:close'
}

async function load() {
  loading.value = true
  try {
    const data = await pageWorkOrders(query)
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

async function loadDevices() {
  if (devices.value.length) return
  const data = await pageDevices({ page: 1, size: 100 })
  devices.value = data.records
}

function handleSearch() {
  query.page = 1
  load()
}

function resetQuery() {
  Object.assign(query, { page: 1, keyword: '', status: '', priority: '' })
  load()
}

// 当前状态是否允许某个动作（前端仅控制按钮显示，后端会强制校验）
function can(row, actionName) {
  const allowed = STATUS_ACTIONS[row.status] || []
  return allowed.includes(actionName) && userStore.hasPerm(ACTION_PERMISSION[actionName])
}

function canEdit(row) {
  return ['DRAFT', 'REJECTED'].includes(row.status) && userStore.hasPerm('workorder:update')
}

function canDelete(row) {
  return ['DRAFT', 'REJECTED'].includes(row.status) && userStore.hasPerm('workorder:delete')
}

async function openCreate() {
  await loadDevices()
  Object.assign(form, { id: null, deviceId: null, title: '', description: '', priority: 'MEDIUM' })
  dialogVisible.value = true
}

async function openEdit(row) {
  await loadDevices()
  Object.assign(form, {
    id: row.id,
    deviceId: row.deviceId,
    title: row.title,
    description: row.description,
    priority: row.priority
  })
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = {
      deviceId: form.deviceId,
      title: form.title,
      description: form.description,
      priority: form.priority
    }
    if (form.id) {
      await updateWorkOrder(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await createWorkOrder(payload)
      ElMessage.success('创建成功，工单状态为草稿，请提交审批')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function openDetail(row) {
  detail.value = row
  logs.value = await getWorkOrderLogs(row.id)
  detailVisible.value = true
}

async function handleSubmit(row) {
  await ElMessageBox.confirm(`确定提交工单「${row.title}」审批吗？`, '提示', { type: 'info' })
  await submitWorkOrder(row.id)
  ElMessage.success('提交成功')
  load()
}

async function handleResubmit(row) {
  await ElMessageBox.confirm('确定重新提交该工单吗？', '提示', { type: 'info' })
  await resubmitWorkOrder(row.id)
  ElMessage.success('重新提交成功')
  load()
}

function openAction(row, type) {
  const titles = {
    approve: '审批通过',
    reject: '审批驳回',
    assign: '指派维修工程师',
    complete: '完成维修'
  }
  Object.assign(action, {
    visible: true,
    type,
    title: titles[type],
    order: row,
    remark: '',
    result: '',
    technicianId: null,
    loading: false
  })
  if (type === 'assign') {
    loadTechnicians()
  }
}

async function loadTechnicians() {
  const data = await pageUsers({ page: 1, size: 100, roleCode: 'TECHNICIAN', status: 1 })
  technicians.value = data.records
}

async function confirmAction() {
  const order = action.order
  action.loading = true
  try {
    if (action.type === 'approve') {
      await approveWorkOrder(order.id, action.remark)
      ElMessage.success('审批通过')
    } else if (action.type === 'reject') {
      if (!action.remark) {
        ElMessage.warning('驳回必须填写原因')
        return
      }
      await rejectWorkOrder(order.id, action.remark)
      ElMessage.success('已驳回')
    } else if (action.type === 'assign') {
      if (!action.technicianId) {
        ElMessage.warning('请选择维修工程师')
        return
      }
      await assignWorkOrder(order.id, { technicianId: action.technicianId, remark: action.remark })
      ElMessage.success('指派成功')
    } else if (action.type === 'complete') {
      if (!action.result) {
        ElMessage.warning('请填写维修结果')
        return
      }
      await completeWorkOrder(order.id, action.result)
      ElMessage.success('维修完成')
    }
    action.visible = false
    load()
  } finally {
    action.loading = false
  }
}

async function handleStart(row) {
  await ElMessageBox.confirm('确定接单并开始维修吗？', '提示', { type: 'info' })
  await startWorkOrder(row.id)
  ElMessage.success('已开始维修')
  load()
}

async function handleClose(row) {
  await ElMessageBox.confirm('确定验收关闭该工单吗？', '提示', { type: 'info' })
  await closeWorkOrder(row.id)
  ElMessage.success('工单已关闭')
  load()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除工单「${row.title}」吗？`, '提示', { type: 'warning' })
  await deleteWorkOrder(row.id)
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
.log-status {
  color: #909399;
  font-size: 12px;
}
.log-remark {
  color: #606266;
  font-size: 13px;
  margin-top: 4px;
}
</style>
