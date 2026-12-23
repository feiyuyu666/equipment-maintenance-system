import request from './request'

// 角色与权限管理接口
export const listRoles = () => request.get('/roles')
export const createRole = (data) => request.post('/roles', data)
export const updateRole = (id, data) => request.put(`/roles/${id}`, data)
export const deleteRole = (id) => request.delete(`/roles/${id}`)
export const assignRolePermissions = (id, permissionIds) =>
  request.put(`/roles/${id}/permissions`, { permissionIds })
export const listPermissions = () => request.get('/permissions')
