import request from './request'

// 工单管理接口
export const pageWorkOrders = (params) => request.get('/work-orders', { params })
export const getWorkOrder = (id) => request.get(`/work-orders/${id}`)
export const getWorkOrderLogs = (id) => request.get(`/work-orders/${id}/logs`)
export const createWorkOrder = (data) => request.post('/work-orders', data)
export const updateWorkOrder = (id, data) => request.put(`/work-orders/${id}`, data)
export const deleteWorkOrder = (id) => request.delete(`/work-orders/${id}`)
export const submitWorkOrder = (id) => request.post(`/work-orders/${id}/submit`, {})
export const resubmitWorkOrder = (id) => request.post(`/work-orders/${id}/resubmit`, {})
export const approveWorkOrder = (id, remark) => request.post(`/work-orders/${id}/approve`, { remark })
export const rejectWorkOrder = (id, remark) => request.post(`/work-orders/${id}/reject`, { remark })
export const assignWorkOrder = (id, data) => request.post(`/work-orders/${id}/assign`, data)
export const startWorkOrder = (id) => request.post(`/work-orders/${id}/start`, {})
export const completeWorkOrder = (id, result) => request.post(`/work-orders/${id}/complete`, { result })
export const closeWorkOrder = (id) => request.post(`/work-orders/${id}/close`, {})
