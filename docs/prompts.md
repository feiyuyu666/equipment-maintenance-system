# AI 使用说明与核心提示词

## 一、使用的 AI 工具

- 工具：Trae 内置 AI 编程助手（对话式）
- 用途：工程骨架搭建、JWT 认证链路、RBAC 接口、工单状态机、Vue 演示页面、README / 报告初稿
- 原则：AI 生成的代码逐行阅读后落地，通过 41 项接口自动化断言与前端 `npm run build` 验证；关键逻辑（权限加载、状态机、归属校验）由本人核对并补充注释。

## 二、核心提示词与对应代码

### 提示词 1：工程骨架与统一返回

> 使用 Spring Boot 3.3 + MyBatis-Plus + Spring Security 创建一个工业设备运维管理系统的后端工程，包名 com.wzut.ems，分 controller/service/mapper/entity/dto/vo 层，提供统一的 {code,message,data,timestamp} 返回结构和全局异常处理，异常不能把堆栈返回给前端。

对应文件：

- `backend/pom.xml`
- `common/Result.java`、`common/PageResult.java`、`common/BusinessException.java`、`common/GlobalExceptionHandler.java`

本人修改：

- 增加 `PageResult` 分页结构；
- 异常处理中单独处理 401/403/409/400，并统一使用中文提示；
- 调整依赖版本为 Spring Boot 3.3.5、MyBatis-Plus 3.5.7、jjwt 0.12.5。

### 提示词 2：JWT 登录、退出与黑名单

> 用 Spring Security 6 + JWT 实现无状态登录：注册时 BCrypt 加密、密码 6-32 位且包含字母和数字、用户名唯一；登录失败统一提示"用户名或密码错误"；退出登录要把 JWT 加入服务端黑名单，使旧 Token 立即返回 401；每次请求都要校验签名、过期时间和黑名单。

对应文件：

- `security/JwtTokenProvider.java`、`security/JwtAuthenticationFilter.java`
- `security/LoginUser.java`、`security/UserDetailsServiceImpl.java`
- `security/RestAuthenticationEntryPoint.java`、`security/RestAccessDeniedHandler.java`
- `service/impl/AuthServiceImpl.java`、`controller/AuthController.java`
- `entity/TokenBlacklist.java`、`mapper/TokenBlacklistMapper.java`

本人修改：

- 令牌使用 `jti` 唯一标识，黑名单表建唯一索引；
- 过滤器在每次请求时按 userId 重新加载角色权限，使权限修改后下一次请求立即生效；
- 增加过期黑名单记录清理逻辑（登录时顺带清理）。

### 提示词 3：RBAC 五表模型与管理接口

> 设计用户、角色、权限、用户-角色、角色-权限五张表的 RBAC 模型，支持用户多角色；提供用户增删改查、启用禁用、分配角色，角色增删改查、分配权限接口；接口用 @PreAuthorize 做接口级鉴权；提供查询当前用户权限的接口；管理员改权限后用户下一次请求立即生效。

对应文件：

- `backend/src/main/resources/db/schema.sql`、`db/data.sql`
- `controller/UserController.java`、`controller/RoleController.java`、`controller/PermissionController.java`
- `service/impl/UserServiceImpl.java`、`service/impl/RoleServiceImpl.java`
- `resources/mapper/SysUserMapper.xml`、`SysRoleMapper.xml`

本人修改：

- 增加内置角色保护（不可删除、不可改编码、超管权限不可修改）；
- 增加"不能删除/禁用自己""不能移除自己的超管角色"等防误操作校验；
- 用户分页查询改为 XML 中的关联查询 + 批量填充角色，避免 N+1。

### 提示词 4：设备与工单业务、状态机

> 实现设备台账和维修工单两个业务实体，设备与工单是一对多；工单状态为 DRAFT/PENDING/APPROVED/REJECTED/IN_PROGRESS/COMPLETED/CLOSED/CANCELLED，不同角色负责不同步骤；非法状态跳转必须被后端拒绝；普通用户只能修改/删除自己创建的工单，工程师只能完成指派给自己的工单；列表支持服务端分页和关键字筛选。

对应文件：

- `entity/Device.java`、`entity/WorkOrder.java`、`entity/WorkOrderLog.java`
- `enums/WorkOrderStatus.java`、`enums/WorkOrderAction.java`
- `service/impl/DeviceServiceImpl.java`、`service/impl/WorkOrderServiceImpl.java`
- `controller/DeviceController.java`、`controller/WorkOrderController.java`
- `resources/mapper/WorkOrderMapper.xml`

本人修改：

- 把"动作 → 起止状态 → 所需权限"集中到枚举，Service 的 `doTransition` 统一校验；
- 在业务层增加第二道权限校验，防止绕过 Controller 注解；
- 增加设备状态联动（审批后维保、完成后运行）与工单流转日志；
- 为工单号增加唯一索引与随机后缀，避免并发重复。

### 提示词 5：Vue 3 演示前端

> 用 Vue 3 + Element Plus + Pinia + Vue Router + Axios 写一个演示前端，包含登录、注册、工单列表（含提交/审批/驳回/指派/接单/完成/关闭按钮）、设备管理、用户管理、角色权限分配页面；登录后保存 Token，请求自动携带 Authorization 头；按钮按权限显示，但权限校验以后端为准。

对应文件：

- `frontend/src/api/*.js`、`frontend/src/stores/user.js`、`frontend/src/router/index.js`
- `frontend/src/views/Login.vue`、`Register.vue`、`Layout.vue`
- `frontend/src/views/WorkOrderList.vue`、`DeviceList.vue`、`UserList.vue`、`RoleList.vue`

本人修改：

- 调整接口路径与后端保持一致，统一处理 401 跳转登录；
- 增加工单详情抽屉与流转时间线、角色权限分配弹窗；
- 修复表单校验规则（密码、用户名、设备编号）与后端保持一致。

### 提示词 6：课程设计报告

> 根据本项目的实际代码与功能，按温州理工学院课程设计报告模板撰写报告，包含摘要、Abstract、绪论、相关技术、需求分析、系统设计、系统实现、系统测试、总结与展望、参考文献、致谢，内容要与实现一致，不要编造未完成的功能。

对应文件：

- `docs/开放性考试任务书-王泽一-24219111412-24计科四.docx`

本人修改：

- 核对报告中出现的接口、表结构、角色权限与代码一致；
- 补充测试结果（41 项断言）与已知限制。

## 三、未使用 AI 的部分

- 需求取舍、RBAC 权限矩阵的具体划分、状态机动作设计由本人确定；
- 所有接口通过 Postman/脚本实际调用验证，报告中测试结论来自真实运行结果；
- 没有使用若依、JeecgBoot 等脚手架代码。
