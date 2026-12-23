import request from './request'

// 用户管理接口
export const pageUsers = (params) => request.get('/users', { params })
export const getUser = (id) => request.get(`/users/${id}`)
export const createUser = (data) => request.post('/users', data)
export const updateUser = (id, data) => request.put(`/users/${id}`, data)
export const deleteUser = (id) => request.delete(`/users/${id}`)
export const assignUserRoles = (id, roleIds) => request.put(`/users/${id}/roles`, { roleIds })
