# 接口文档

- Swagger UI：<http://localhost:8080/swagger-ui.html>
- OpenAPI JSON：<http://localhost:8080/v3/api-docs>

## 通用约定

1. 除注册、登录外，所有接口都需要请求头：`Authorization: Bearer <token>`。
2. 统一返回结构：

```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": "2026-12-23 19:50:00"
}
```

`code` 与 HTTP 状态码一致：200 成功、400 参数/状态非法、401 未认证或 Token 失效、403 无权限、404 不存在、409 唯一约束冲突、500 服务器异常。

3. 分页返回结构（`data` 字段内）：

```json
{
  "page": 1,
  "size": 10,
  "total": 7,
  "records": []
}
```

4. 权限编码写在每个接口的 `@PreAuthorize` 中，无权限时返回 403，与前端是否显示按钮无关。

## 1. 认证 `/api/auth`

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | 放行 | 注册，用户名唯一，密码 6-32 位含字母数字，默认 OPERATOR 角色 |
| POST | `/api/auth/login` | 放行 | 登录，返回 token、expiresIn、用户角色与权限 |
| POST | `/api/auth/logout` | 登录 | 当前 JWT 加入黑名单，旧 Token 立即失效 |
| GET | `/api/auth/me` | 登录 | 当前用户角色与权限编码 |

注册请求：

```json
{ "username": "zhangsan", "password": "test1234", "nickname": "张三", "email": "zhangsan@example.com" }
```

登录请求：

```json
{ "username": "operator", "password": "operator123" }
```

登录响应数据：

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 7200,
  "user": {
    "id": 4,
    "username": "operator",
    "nickname": "张操作员",
    "roles": ["OPERATOR"],
    "permissions": ["device:list", "workorder:list", "workorder:create", "..."]
  }
}
```

## 2. 用户管理 `/api/users`

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/users?page=1&size=10&keyword=&status=&roleCode=` | `user:list` | 分页查询，支持用户名/昵称、状态、角色筛选 |
| GET | `/api/users/{id}` | `user:list` | 用户详情（含角色，不含密码） |
| POST | `/api/users` | `user:create` | 新增用户，可同时分配角色 |
| PUT | `/api/users/{id}` | `user:update` | 修改昵称、邮箱、启用状态 |
| DELETE | `/api/users/{id}` | `user:delete` | 删除用户（不能删除自己与超管） |
| PUT | `/api/users/{id}/roles` | `user:assign-role` | 分配多个角色 |

新增用户请求：

```json
{
  "username": "inspector1",
  "password": "test1234",
  "nickname": "巡检员一号",
  "email": "inspector1@example.com",
  "status": 1,
  "roleIds": [3]
}
```

分配角色请求：

```json
{ "roleIds": [2, 3] }
```

## 3. 角色与权限管理

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/roles` | `role:list` | 全部角色（含已分配权限 ID） |
| POST | `/api/roles` | `role:create` | 新增角色 |
| PUT | `/api/roles/{id}` | `role:update` | 修改角色（内置角色编码不可改） |
| DELETE | `/api/roles/{id}` | `role:delete` | 删除角色（内置/已分配不可删） |
| PUT | `/api/roles/{id}/permissions` | `role:assign-permission` | 分配权限，立即生效 |
| GET | `/api/permissions` | `permission:list` | 全部权限清单 |

角色保存请求：

```json
{ "code": "INSPECTOR", "name": "巡检员", "description": "负责设备巡检" }
```

分配权限请求：

```json
{ "permissionIds": [1, 5, 12, 13] }
```

## 4. 设备管理 `/api/devices`

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/devices?page=1&size=10&keyword=&status=` | `device:list` | 分页查询（编号/名称、状态） |
| GET | `/api/devices/{id}` | `device:list` | 设备详情 |
| POST | `/api/devices` | `device:create` | 新增设备（编号唯一） |
| PUT | `/api/devices/{id}` | `device:update` | 修改设备 |
| DELETE | `/api/devices/{id}` | `device:delete` | 删除设备（存在工单时拒绝） |

设备保存请求：

```json
{
  "deviceCode": "DEV-CNC-004",
  "deviceName": "数控机床 D",
  "deviceType": "数控机床",
  "location": "一号车间 B 区",
  "status": "RUNNING",
  "remark": "新增设备"
}
```

状态取值：`RUNNING` 运行中、`STOPPED` 已停机、`FAULT` 故障、`MAINTENANCE` 维保中。

## 5. 工单管理 `/api/work-orders`

| 方法 | 路径 | 权限 | 状态变化 |
| --- | --- | --- | --- |
| GET | `/api/work-orders?page=1&size=10&keyword=&status=&priority=&deviceId=&createdBy=&assignedTo=` | `workorder:list` | — |
| GET | `/api/work-orders/{id}` | `workorder:list` | — |
| GET | `/api/work-orders/{id}/logs` | `workorder:list` | — |
| POST | `/api/work-orders` | `workorder:create` | 创建后为 DRAFT |
| PUT | `/api/work-orders/{id}` | `workorder:update` | 仅本人草稿/驳回可改 |
| DELETE | `/api/work-orders/{id}` | `workorder:delete` | 仅本人草稿/驳回可删 |
| POST | `/api/work-orders/{id}/submit` | `workorder:submit` | DRAFT → PENDING |
| POST | `/api/work-orders/{id}/resubmit` | `workorder:submit` | REJECTED → PENDING |
| POST | `/api/work-orders/{id}/approve` | `workorder:approve` | PENDING → APPROVED |
| POST | `/api/work-orders/{id}/reject` | `workorder:approve` | PENDING → REJECTED，必须填原因 |
| POST | `/api/work-orders/{id}/assign` | `workorder:assign` | APPROVED 状态指派工程师 |
| POST | `/api/work-orders/{id}/start` | `workorder:process` | APPROVED → IN_PROGRESS |
| POST | `/api/work-orders/{id}/complete` | `workorder:complete` | IN_PROGRESS → COMPLETED，必须填结果 |
| POST | `/api/work-orders/{id}/close` | `workorder:close` | COMPLETED → CLOSED |

创建工单请求：

```json
{
  "deviceId": 1,
  "title": "主轴异响需要检修",
  "description": "转速超过 3000 转/分时出现规律性异响",
  "priority": "HIGH"
}
```

提交/审批等动作请求体（可为空）：

```json
{ "remark": "审批通过，请尽快处理" }
```

驳回请求（必填）：

```json
{ "remark": "故障描述不清晰，请补充现场照片" }
```

指派请求：

```json
{ "technicianId": 3, "remark": "请今天处理" }
```

完成维修请求：

```json
{ "result": "更换主轴轴承并完成试运行，异响消失" }
```

工单详情响应数据：

```json
{
  "id": 3,
  "orderNo": "WO2026120310151",
  "deviceId": 4,
  "deviceCode": "DEV-PLC-001",
  "deviceName": "PLC 控制柜",
  "title": "控制柜散热风扇故障",
  "description": "控制柜内温度偏高，散热风扇不转。",
  "priority": "MEDIUM",
  "status": "APPROVED",
  "createdBy": 4,
  "createdByName": "张操作员",
  "assignedTo": 3,
  "assignedToName": "李工",
  "result": null,
  "createdAt": "2026-12-03 10:15:00",
  "updatedAt": "2026-12-03 10:35:00"
}
```

## 6. 常见错误示例

| 场景 | HTTP | 返回 |
| --- | --- | --- |
| 未带 Token | 401 | `{"code":401,"message":"未登录或登录已过期","data":null}` |
| 退出后使用旧 Token | 401 | 同上 |
| 操作员调用新增设备 | 403 | `{"code":403,"message":"无权限访问该接口","data":null}` |
| 非本人修改工单 | 403 | `{"code":403,"message":"只能操作自己创建的工单","data":null}` |
| 非指派工程师接单 | 403 | `{"code":403,"message":"只能处理指派给自己的工单","data":null}` |
| 草稿直接完成 | 400 | `{"code":400,"message":"工单当前状态为[草稿]，不允许执行[完成维修]操作","data":null}` |
| 缺少必填参数 | 400 | `{"code":400,"message":"工单标题不能为空","data":null}` |
| 用户名重复 | 409 | `{"code":409,"message":"用户名已被注册","data":null}` |
