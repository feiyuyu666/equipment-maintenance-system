// 前端字典常量：与后端枚举保持一致，仅用于展示

// 工单状态
export const WORK_ORDER_STATUS = {
  DRAFT: { label: '草稿', type: 'info' },
  PENDING: { label: '待审批', type: 'warning' },
  APPROVED: { label: '待维修', type: 'primary' },
  REJECTED: { label: '已驳回', type: 'danger' },
  IN_PROGRESS: { label: '维修中', type: 'warning' },
  COMPLETED: { label: '已完成', type: 'success' },
  CLOSED: { label: '已关闭', type: 'info' },
  CANCELLED: { label: '已撤销', type: 'info' }
}

// 工单优先级
export const WORK_ORDER_PRIORITY = {
  LOW: { label: '低', type: 'info' },
  MEDIUM: { label: '中', type: 'warning' },
  HIGH: { label: '高', type: 'danger' }
}

// 设备状态
export const DEVICE_STATUS = {
  RUNNING: { label: '运行中', type: 'success' },
  STOPPED: { label: '已停机', type: 'info' },
  FAULT: { label: '故障', type: 'danger' },
  MAINTENANCE: { label: '维保中', type: 'warning' }
}

// 工单动作名称（用于流转日志展示）
export const WORK_ORDER_ACTION = {
  CREATE: '创建工单',
  SUBMIT: '提交工单',
  APPROVE: '审批通过',
  REJECT: '审批驳回',
  ASSIGN: '指派工程师',
  START: '开始维修',
  COMPLETE: '完成维修',
  CLOSE: '验收关闭',
  RESUBMIT: '重新提交',
  CANCEL: '撤销工单'
}

// 状态 -> 可用动作（前端只负责展示按钮，真正校验在后端）
export const STATUS_ACTIONS = {
  DRAFT: ['submit'],
  PENDING: ['approve', 'reject'],
  APPROVED: ['assign', 'start'],
  IN_PROGRESS: ['complete'],
  COMPLETED: ['close'],
  REJECTED: ['resubmit']
}
