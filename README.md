# 工业设备运维工单管理系统（Vue 3 + Spring Boot 3）

> 《工业互联网应用系统后端技术》开放性考试（课程设计）项目
> 姓名：王泽一　学号：24219111412　班级：24 计科四
> 代码仓库：<https://github.com/feiyuyu666/equipment-maintenance-system>

---

## 一、项目简介

**题目名称**：基于 Vue 3 与 Spring Boot 的工业设备运维工单管理系统

**解决的问题**：工业现场的设备故障报修长期依赖电话、微信群，存在"报修无记录、处理无跟踪、责任不清晰"的问题。本系统把设备台账与维修工单搬到线上，形成
「设备操作员报修 → 运维主管审批/指派 → 维修工程师维修 → 主管验收关闭」的闭环，并对每一步操作做权限控制与留痕。

**目标用户**：

| 用户 | 使用场景 |
| --- | --- |
| 设备操作员 | 发现设备故障后创建并提交报修工单，跟踪自己工单的处理进度 |
| 运维主管 | 维护设备台账，审批报修、指派维修工程师、验收关闭工单 |
| 维修工程师 | 接收指派、开始维修、填写维修结果 |
| 超级管理员 | 管理系统用户、角色与权限，处理异常情况 |

**系统定位**：前后端分离 Web 系统，后端为考核重点（分层架构、RBAC、JWT 认证、状态机、参数校验、统一异常），前端用于演示接口调用效果。

---

## 二、信息表

| 姓名 | 学号 | 班级 | 负责模块 | 主要文件/目录 |
| --- | --- | --- | --- | --- |
| 王泽一 | 24219111412 | 24 计科四 | 全部模块（个人独立完成） | `backend/src/main/java/com/wzut/ems/`、`frontend/src/`、`docs/` |

主要代码位置：

| 模块 | 目录 |
| --- | --- |
| 启动类与全局配置 | `backend/src/main/java/com/wzut/ems/EmsApplication.java`、`config/` |
| 认证与权限 | `security/`、`controller/AuthController.java` |
| RBAC 用户/角色/权限 | `controller/UserController.java`、`controller/RoleController.java`、`service/impl/UserServiceImpl.java`、`service/impl/RoleServiceImpl.java` |
| 设备与工单业务 | `controller/DeviceController.java`、`controller/WorkOrderController.java`、`service/impl/WorkOrderServiceImpl.java`、`enums/` |
| 数据访问 | `mapper/`、`resources/mapper/*.xml` |
| 建库脚本 | `backend/src/main/resources/db/schema.sql`、`db/data.sql` |
| 前端演示 | `frontend/src/views/`、`frontend/src/api/` |

---

## 三、技术栈

| 层次 | 技术 | 版本 |
| --- | --- | --- |
| 运行环境 | JDK | 21（编译目标 Java 17，兼容 JDK 17+） |
| 后端框架 | Spring Boot | 3.3.5 |
| 安全框架 | Spring Security | 6.3.x（随 Spring Boot 3.3.5） |
| 持久层 | MyBatis-Plus | 3.5.7 |
| 令牌 | JJWT（jjwt-api / impl / jackson） | 0.12.5 |
| 接口文档 | SpringDoc OpenAPI（Swagger UI） | 2.6.0 |
| 数据库 | H2 Database（文件模式，MySQL 兼容模式） | 2.2.224 |
| 参数校验 | Jakarta Bean Validation（spring-boot-starter-validation） | 随 Spring Boot |
| 构建工具 | Maven | 3.9.x |
| 前端框架 | Vue | 3.5.13 |
| 前端路由/状态 | Vue Router / Pinia | 4.4.5 / 2.2.6 |
| UI 组件库 | Element Plus | 2.8.x |
| HTTP 客户端 | Axios | 1.7.7 |
| 前端构建 | Vite | 5.4.x |
| 版本管理 | Git + GitHub / GitLab | — |

> 未使用 Redis：任务书中 Redis 为可选项。退出登录的 JWT 黑名单落在数据库表 `sys_token_blacklist` 中，同样满足"服务端使凭证失效"的要求。

---

## 四、系统架构

### 4.1 总体架构图

```mermaid
flowchart LR
    U["浏览器<br/>Vue 3 SPA（Element Plus）"] -->|"HTTP/JSON<br/>Authorization: Bearer JWT"| V["Vite 开发服务器<br/>:5173（/api 反向代理）"]
    V -->|"/api/**"| B["Spring Boot 3 后端<br/>:8080"]
    B --> S["Spring Security 过滤器链<br/>JwtAuthenticationFilter"]
    S --> C["Controller 层<br/>参数接收 + @PreAuthorize"]
    C --> SV["Service 层<br/>业务规则 / 状态机 / 归属校验"]
    SV --> M["Mapper 层<br/>MyBatis-Plus"]
    M --> DB[("H2 数据库文件<br/>backend/data/ems.mv.db")]
    B --> DOC["Swagger UI<br/>/swagger-ui.html"]
```

### 4.2 后端分层（MVC）与包结构

```text
com.wzut.ems
├── EmsApplication.java         启动类
├── common/                     统一返回 Result、分页 PageResult、业务异常、全局异常处理
├── config/                     Security、MyBatis-Plus 分页、自动填充、Jackson、OpenAPI 配置
├── controller/                 接口层：只做参数接收、权限注解与结果返回
├── service/                    业务接口
│   └── impl/                   业务实现：状态机、数据归属校验、事务
├── mapper/                     数据访问接口
├── entity/                     数据库实体（仅内部使用，不直接返回前端）
├── dto/                        请求参数对象（Bean Validation 注解）
├── vo/                         返回给前端的视图对象（不含密码）
├── enums/                      工单状态与动作枚举（状态机规则）
└── security/                   JWT 工具、过滤器、UserDetails、401/403 处理器、SecurityUtils
```

分层约束：

- Controller 不写业务逻辑，只接收参数、调用 Service、包装 `Result`；
- Service 负责业务规则（状态流转、唯一性、归属校验）并开启事务；
- Mapper 只做数据访问，复杂 SQL 放在 `resources/mapper/*.xml`；
- 数据库实体不出现在接口返回值中，统一转换为 VO，用户密码字段永不返回。

### 4.3 一次请求的认证与权限校验流程

```mermaid
sequenceDiagram
    autonumber
    participant C as 浏览器
    participant F as JwtAuthenticationFilter
    participant DB as 数据库
    participant SC as SecurityContext
    participant CT as Controller
    participant SV as Service

    C->>F: POST /api/auth/login {username, password}
    F->>DB: 查询用户 + BCrypt 校验密码
    F-->>C: 返回 JWT（含 jti、subject=userId、过期时间）

    C->>F: GET /api/work-orders（Authorization: Bearer JWT）
    F->>F: 校验签名与过期时间
    F->>DB: 查询 jti 是否在黑名单（退出登录后失效）
    F->>DB: 按 userId 实时加载角色与权限编码
    F->>SC: 写入 Authentication(authorities)
    SC->>CT: 放行请求
    CT->>CT: @PreAuthorize("hasAuthority('workorder:list')")
    alt 没有权限
        CT-->>C: 403 {"code":403,"message":"无权限访问该接口"}
    else 有权限
        CT->>SV: 调用业务方法
        SV->>DB: 校验状态机 / 数据归属后读写
        SV-->>CT: 返回 VO
        CT-->>C: 200 {"code":200,"message":"success","data":...}
    end
```

关键点：**每次请求都从数据库重新加载权限**，所以管理员修改角色权限后，用户不必重新登录，下一次请求即按新权限校验（满足"权限实时生效"）。

---

## 五、RBAC 设计

### 5.1 数据模型

- `sys_user` 用户表
- `sys_role` 角色表
- `sys_permission` 权限表（接口/操作级，如 `workorder:approve`）
- `sys_user_role` 用户-角色关联表（支持一个用户多个角色）
- `sys_role_permission` 角色-权限关联表

### 5.2 角色列表

| 角色编码 | 角色名称 | 说明 |
| --- | --- | --- |
| `SUPER_ADMIN` | 超级管理员 | 全部权限，负责用户/角色管理 |
| `OPS_MANAGER` | 运维主管 | 设备台账维护、工单审批/指派/验收 |
| `TECHNICIAN` | 维修工程师 | 接单、维修、填写维修结果 |
| `OPERATOR` | 设备操作员 | 报修、提交工单，只能操作自己创建的工单 |

### 5.3 「角色 × 权限」矩阵

| 权限编码 | 说明 | 超级管理员 | 运维主管 | 维修工程师 | 设备操作员 |
| --- | --- | :---: | :---: | :---: | :---: |
| `device:list` | 查看设备 | ✓ | ✓ | ✓ | ✓ |
| `device:create` | 新增设备 | ✓ | ✓ |  |  |
| `device:update` | 修改设备 | ✓ | ✓ |  |  |
| `device:delete` | 删除设备 | ✓ | ✓ |  |  |
| `workorder:list` | 查看工单/日志 | ✓ | ✓ | ✓ | ✓ |
| `workorder:create` | 创建工单 | ✓ | ✓ |  | ✓ |
| `workorder:update` | 修改工单 | ✓ | ✓ |  | ✓ |
| `workorder:delete` | 删除工单 | ✓ |  |  | ✓ |
| `workorder:submit` | 提交/重新提交 | ✓ |  |  | ✓ |
| `workorder:approve` | 审批通过/驳回 | ✓ | ✓ |  |  |
| `workorder:assign` | 指派工程师 | ✓ | ✓ |  |  |
| `workorder:process` | 接单/开始维修 | ✓ |  | ✓ |  |
| `workorder:complete` | 完成维修 | ✓ |  | ✓ |  |
| `workorder:close` | 验收关闭 | ✓ | ✓ |  |  |
| `user:list` | 查看用户 | ✓ | ✓ |  |  |
| `user:create` | 新增用户 | ✓ |  |  |  |
| `user:update` | 修改/禁用用户 | ✓ |  |  |  |
| `user:delete` | 删除用户 | ✓ |  |  |  |
| `user:assign-role` | 分配角色 | ✓ |  |  |  |
| `role:list` | 查看角色 | ✓ |  |  |  |
| `role:create` | 新增角色 | ✓ |  |  |  |
| `role:update` | 修改角色 | ✓ |  |  |  |
| `role:delete` | 删除角色 | ✓ |  |  |  |
| `role:assign-permission` | 分配权限 | ✓ |  |  |  |
| `permission:list` | 查看权限清单 | ✓ |  |  |  |

权限数量：25 项；超级管理员 25 项、运维主管 11 项、维修工程师 4 项、设备操作员 6 项。

### 5.4 权限校验在代码中的实现位置

| 环节 | 实现位置 | 说明 |
| --- | --- | --- |
| 登录签发令牌 | `security/JwtTokenProvider.java` | HS256 签名，2 小时过期，`jti` 唯一标识 |
| 每次请求认证 | `security/JwtAuthenticationFilter.java` | 验签、验过期、查黑名单、实时加载权限 |
| 权限装配 | `security/UserDetailsServiceImpl.java`、`security/LoginUser.java` | 权限编码 → `GrantedAuthority` |
| 接口级强制校验 | 各 `Controller` 方法上的 `@PreAuthorize("hasAuthority('...')")` | 无权限返回 403，绕过前端直接调接口同样被拦截 |
| 业务层二次校验 | `service/impl/WorkOrderServiceImpl.java#doTransition` | 动作所需权限 + 状态机校验 |
| 数据归属校验 | `WorkOrderServiceImpl#checkCreator`、`#start`、`#complete` | 只能改/删自己的工单，只能完成指派给自己的工单 |
| 403/401 统一输出 | `security/RestAccessDeniedHandler.java`、`RestAuthenticationEntryPoint.java`、`common/GlobalExceptionHandler.java` | 返回 `{code,message,data}` |
| 权限配置即时生效 | `RoleServiceImpl#assignPermissions` + 每请求实时加载 | 不把权限写死在代码里 |

### 5.5 工单状态机与角色分工

```mermaid
stateDiagram-v2
    [*] --> DRAFT: 操作员创建
    DRAFT --> PENDING: 提交（操作员）
    DRAFT --> CANCELLED: 撤销（操作员）
    PENDING --> APPROVED: 审批通过（主管）
    PENDING --> REJECTED: 驳回（主管，必填原因）
    REJECTED --> PENDING: 重新提交（操作员）
    APPROVED --> IN_PROGRESS: 接单/开始维修（工程师）
    IN_PROGRESS --> COMPLETED: 完成维修（工程师，必填结果）
    COMPLETED --> CLOSED: 验收关闭（主管）
    CLOSED --> [*]
    CANCELLED --> [*]
```

任何不在上图内的跳转（例如草稿直接完成维修）都会被后端拒绝，返回 400 并说明当前状态与动作。

---

## 六、数据库设计

### 6.1 ER 图

```mermaid
erDiagram
    SYS_USER ||--o{ SYS_USER_ROLE : "拥有"
    SYS_ROLE ||--o{ SYS_USER_ROLE : "被分配"
    SYS_ROLE ||--o{ SYS_ROLE_PERMISSION : "拥有"
    SYS_PERMISSION ||--o{ SYS_ROLE_PERMISSION : "被授予"
    SYS_USER ||--o{ WORK_ORDER : "报修"
    SYS_USER ||--o{ WORK_ORDER : "维修"
    DEVICE ||--o{ WORK_ORDER : "产生"
    WORK_ORDER ||--o{ WORK_ORDER_LOG : "流转记录"
    SYS_USER ||--o{ SYS_TOKEN_BLACKLIST : "退出令牌"

    SYS_USER {
        bigint id PK
        varchar username UK
        varchar password "BCrypt 哈希"
        varchar nickname
        varchar email
        tinyint status "1启用 0禁用"
        timestamp created_at
        timestamp updated_at
    }
    SYS_ROLE {
        bigint id PK
        varchar code UK
        varchar name
        varchar description
    }
    SYS_PERMISSION {
        bigint id PK
        varchar code UK
        varchar name
        varchar type
    }
    SYS_USER_ROLE {
        bigint id PK
        bigint user_id FK
        bigint role_id FK
    }
    SYS_ROLE_PERMISSION {
        bigint id PK
        bigint role_id FK
        bigint permission_id FK
    }
    DEVICE {
        bigint id PK
        varchar device_code UK
        varchar device_name
        varchar device_type
        varchar location
        varchar status
        bigint created_by
        timestamp created_at
        timestamp updated_at
    }
    WORK_ORDER {
        bigint id PK
        varchar order_no UK
        bigint device_id FK
        varchar title
        varchar description
        varchar priority
        varchar status
        bigint created_by
        bigint assigned_to
        varchar result
        timestamp created_at
        timestamp updated_at
    }
    WORK_ORDER_LOG {
        bigint id PK
        bigint work_order_id FK
        varchar from_status
        varchar to_status
        varchar action
        bigint operator_id
        varchar remark
        timestamp created_at
    }
    SYS_TOKEN_BLACKLIST {
        bigint id PK
        varchar jti UK
        bigint user_id
        timestamp expire_at
        timestamp created_at
    }
```

### 6.2 表说明（共 9 张，≥ 8 张要求）

| # | 表名 | 用途 | 关键约束/索引 |
| --- | --- | --- | --- |
| 1 | `sys_user` | 系统用户，密码 BCrypt 哈希 | `uk_sys_user_username` 唯一 |
| 2 | `sys_role` | 角色定义 | `uk_sys_role_code` 唯一 |
| 3 | `sys_permission` | 接口级权限 | `uk_sys_permission_code` 唯一 |
| 4 | `sys_user_role` | 用户-角色（多对多） | `uk_sys_user_role(user_id, role_id)` + 2 个外键 |
| 5 | `sys_role_permission` | 角色-权限（多对多） | `uk_sys_role_permission(role_id, permission_id)` + 2 个外键 |
| 6 | `device` | 设备台账 | `uk_device_code` 唯一 |
| 7 | `work_order` | 维修工单（设备 1:N） | `uk_work_order_no` 唯一、外键 `device_id`、状态/报修人/维修人索引 |
| 8 | `work_order_log` | 工单流转日志 | 外键 `work_order_id` |
| 9 | `sys_token_blacklist` | 退出登录后的 JWT 黑名单 | `uk_token_jti` 唯一 |

建库脚本：`backend/src/main/resources/db/schema.sql`（建表）与 `db/data.sql`（种子数据），后端启动时自动执行，无需手动建库。

---

## 七、功能清单

### 7.1 认证

- [x] 注册：用户名唯一校验、密码 6–32 位且含字母和数字（后端校验）、默认分配 `OPERATOR` 角色
- [x] 登录：JWT 签发、2 小时过期、失败统一提示"用户名或密码错误"
- [x] 密码安全：BCrypt 加盐哈希存储；所有接口不返回密码字段
- [x] 退出登录：JWT 的 `jti` 写入黑名单，旧 Token 再调用接口返回 401
- [x] 获取当前用户：返回角色与权限编码列表

### 7.2 RBAC 权限管理

- [x] 5 表模型、4 个角色、25 项接口级权限
- [x] 用户管理：分页查询、新增、修改、启用/禁用、删除、分配角色（多角色）
- [x] 角色管理：查询、新增、修改、删除、分配权限
- [x] 后端强制校验：`@PreAuthorize` + 业务层二次校验；无权限 403
- [x] 权限即时生效：每次请求实时加载权限，管理员改权限后下一次请求即生效
- [x] 数据归属校验：只能改/删自己创建的工单；只能完成指派给自己的工单
- [x] 防误操作：不能删除/禁用自己、不能删除超级管理员、不能移除自己的超管角色、内置角色不可删

### 7.3 业务功能

- [x] 设备台账：增删改查、分页、关键字（编号/名称）+ 状态筛选、编号唯一校验、有工单时禁止删除
- [x] 维修工单：增删改查、分页、关键字 + 状态 + 优先级筛选
- [x] 跨角色状态流转：提交 → 审批 → 指派 → 接单 → 完成 → 验收；非法跳转后端拒绝
- [x] 工单流转日志：记录每一步的状态、动作、操作人、备注
- [x] 设备与工单一对多关系；工单审批后设备进入维保状态，完成后恢复运行
- [x] 统一返回格式 `{code, message, data, timestamp}` 与全局异常处理（不返回堆栈）
- [x] Bean Validation 参数校验

### 7.4 按角色可见功能（前端）

| 角色 | 可见页面 | 可执行操作 |
| --- | --- | --- |
| 超级管理员 | 工单、设备、用户、角色 | 全部 |
| 运维主管 | 工单、设备、用户（只读列表） | 设备 CRUD、审批/驳回/指派/关闭工单 |
| 维修工程师 | 工单、设备（只读） | 接单、完成维修 |
| 设备操作员 | 工单、设备（只读） | 创建/修改/删除/提交自己的工单 |

### 7.5 已知限制（如实说明）

1. 数据库使用 H2 文件模式（数据文件 `backend/data/ems.mv.db`，非内存库）。启动时执行 `schema.sql` 会重建表并写入种子数据，便于反复演示；如需保留运行期间的数据，把 `application.yml` 中 `spring.sql.init.mode` 改为 `never` 即可。MySQL 脚本见 `db/mysql/`（可选）。
2. 工单列表按权限开放，未按"只看自己的"做强制过滤（任务只要求改/删的归属校验）；数据归属在后端修改、删除、接单、完成处强制校验。
3. 未实现附件上传、消息通知、统计报表等扩展功能。
4. 前端仅用于演示，权限控制以前端隐藏按钮为辅、后端校验为主。
5. 单页最多查询 100 条（分页插件限制）。

### 7.6 界面预览

维修工单列表（超级管理员登录）：

![维修工单](docs/screenshots/work-orders.jpg)

设备台账：

![设备台账](docs/screenshots/devices.jpg)

---

## 八、接口文档

### 8.1 Swagger UI

后端启动后访问：

- Swagger UI：<http://localhost:8080/swagger-ui.html>
- OpenAPI JSON：<http://localhost:8080/v3/api-docs>

在 Swagger 页面点击 **Authorize**，填入登录接口返回的 Token 即可调试所有接口。

### 8.2 接口清单（摘要）

| 模块 | 方法与路径 | 所需权限 |
| --- | --- | --- |
| 认证 | `POST /api/auth/register`、`POST /api/auth/login`、`POST /api/auth/logout`、`GET /api/auth/me` | 登录/注册放行，其余需登录 |
| 用户 | `GET /api/users`、`GET /api/users/{id}` | `user:list` |
| 用户 | `POST /api/users` | `user:create` |
| 用户 | `PUT /api/users/{id}` | `user:update` |
| 用户 | `DELETE /api/users/{id}` | `user:delete` |
| 用户 | `PUT /api/users/{id}/roles` | `user:assign-role` |
| 角色 | `GET /api/roles` | `role:list` |
| 角色 | `POST /api/roles` | `role:create` |
| 角色 | `PUT /api/roles/{id}` | `role:update` |
| 角色 | `DELETE /api/roles/{id}` | `role:delete` |
| 角色 | `PUT /api/roles/{id}/permissions` | `role:assign-permission` |
| 权限 | `GET /api/permissions` | `permission:list` |
| 设备 | `GET /api/devices`、`GET /api/devices/{id}` | `device:list` |
| 设备 | `POST /api/devices` | `device:create` |
| 设备 | `PUT /api/devices/{id}` | `device:update` |
| 设备 | `DELETE /api/devices/{id}` | `device:delete` |
| 工单 | `GET /api/work-orders`、`GET /api/work-orders/{id}`、`GET /api/work-orders/{id}/logs` | `workorder:list` |
| 工单 | `POST /api/work-orders` | `workorder:create` |
| 工单 | `PUT /api/work-orders/{id}` | `workorder:update` |
| 工单 | `DELETE /api/work-orders/{id}` | `workorder:delete` |
| 工单 | `POST /api/work-orders/{id}/submit`、`/resubmit` | `workorder:submit` |
| 工单 | `POST /api/work-orders/{id}/approve`、`/reject` | `workorder:approve` |
| 工单 | `POST /api/work-orders/{id}/assign` | `workorder:assign` |
| 工单 | `POST /api/work-orders/{id}/start` | `workorder:process` |
| 工单 | `POST /api/work-orders/{id}/complete` | `workorder:complete` |
| 工单 | `POST /api/work-orders/{id}/close` | `workorder:close` |

完整请求参数、响应示例见 [`docs/api.md`](docs/api.md)。

---

## 九、本地运行步骤（15 分钟内可完成）

### 9.1 环境要求

| 软件 | 版本 |
| --- | --- |
| JDK | 17 及以上（推荐 21） |
| Maven | 3.8+ |
| Node.js | 18+（推荐 20/22） |
| 浏览器 | Chrome / Edge |

数据库无需单独安装（H2 文件模式）。

### 9.2 启动后端（自动建库）

```bash
cd backend
mvn spring-boot:run
```

启动成功日志：`Started EmsApplication`。首次启动会自动执行 `db/schema.sql` 与 `db/data.sql`，在 `backend/data/` 下生成 H2 数据文件。

- 后端地址：<http://localhost:8080>
- Swagger：<http://localhost:8080/swagger-ui.html>
- H2 控制台（调试用）：<http://localhost:8080/h2-console>，JDBC URL `jdbc:h2:file:./data/ems`，用户名 `sa`，密码为空

### 9.3 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 <http://localhost:5173>，使用下方演示账号登录。

> 前端通过 Vite 代理把 `/api` 转发到 `http://localhost:8080`，无需额外配置跨域。

### 9.4 可选：切换 MySQL

`backend/src/main/resources/db/mysql/` 提供了 MySQL 8 版本的 `schema.sql` 与 `data.sql`，执行 `application-mysql.yml` 中的配置即可切换（默认不走该配置，保证开箱即用）。

### 9.5 推送到 GitHub / GitLab

项目已托管在 GitHub（公开仓库，教师可直接访问）：

<https://github.com/feiyuyu666/equipment-maintenance-system>

克隆或推送命令：

```bash
git clone https://github.com/feiyuyu666/equipment-maintenance-system.git
# 若要推送自己的修改
git remote add origin git@github.com:feiyuyu666/equipment-maintenance-system.git
git push -u origin main
```

如需迁移到 GitLab，在 GitLab 上新建空仓库后执行 `git remote set-url origin <新仓库地址>` 再推送，并把教师加入成员即可。

---

## 十、演示账号

| 用户名 | 密码 | 角色 | 说明 |
| --- | --- | --- | --- |
| `admin` | `admin123` | 超级管理员 | 全部权限 |
| `manager` | `manager123` | 运维主管 | 设备维护、审批/指派/关闭 |
| `tech` | `tech123` | 维修工程师 | 接单、完成维修 |
| `tech2` | `tech123` | 维修工程师 | 用于演示"只能处理指派给自己的工单" |
| `operator` | `operator123` | 设备操作员 | 报修、提交工单 |

种子数据还包含 6 台设备与 7 张不同状态的工单，登录后可直接演示。

### 现场演示建议顺序

1. 用 `operator` 登录 → 新建工单 → 提交（状态变为待审批）。
2. 用 Postman/curl 或前端用 `manager` 登录 → 审批通过 → 指派 `tech`。
3. 用 `tech2` 尝试接单 → 返回 403（只能处理指派给自己的工单）。
4. 用 `tech` 接单 → 完成维修（填写结果）。
5. 用 `manager` 验收关闭。
6. 用 `manager` 调用 `POST /api/devices` → 返回 403（前端隐藏不算，后端强制校验）。
7. 管理员在"角色权限"中去掉运维主管的 `workorder:approve` → `manager` 再审批 → 403；恢复后立即恢复权限。
8. 退出登录后用旧 Token 调 `/api/auth/me` → 401。

---

## 十一、第三方代码声明

| 依赖 | 用途 | 许可证 |
| --- | --- | --- |
| Spring Boot / Spring Security | 基础框架与安全 | Apache-2.0 |
| MyBatis-Plus | ORM 与分页 | Apache-2.0 |
| JJWT | JWT 签发与解析 | Apache-2.0 |
| SpringDoc OpenAPI | 接口文档 | Apache-2.0 |
| H2 Database | 数据库 | MPL-2.0 / EPL-1.0 |
| Vue 3 / Vue Router / Pinia | 前端框架 | MIT |
| Element Plus | UI 组件库 | MIT |
| Axios | HTTP 客户端 | MIT |
| Vite | 前端构建 | MIT |

- 未使用若依、JeecgBoot、Pig 等全栈后台脚手架，认证、权限、业务代码均为本人编写。
- 除上述开源依赖外，没有拷贝其他项目源码。

---

## 十二、AI 使用说明与核心提示词

- 使用的 AI 工具：Trae 内置 AI 编程助手（对话式代码生成）。
- 使用范围：工程骨架、JWT 认证链路、RBAC 接口、工单状态机、Vue 演示页面、README 与报告初稿。
- 所有生成代码均经过本人阅读、调试与修改，并通过接口测试（41 项断言）与前端构建验证。

核心提示词原文、对应代码文件及本人修改说明见 [`docs/prompts.md`](docs/prompts.md)。

---

## 附：项目结构

```text
equipment-maintenance-system/
├── README.md
├── docs/
│   ├── api.md                    完整接口说明
│   ├── prompts.md                AI 使用说明与核心提示词
│   └── 开放性考试任务书-王泽一-24219111412-24计科四.docx
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/wzut/ems/...  （见 4.2 分层结构）
│       └── resources/
│           ├── application.yml
│           ├── db/schema.sql
│           ├── db/data.sql
│           ├── db/mysql/         MySQL 版脚本（可选）
│           └── mapper/*.xml
└── frontend/
    ├── package.json
    ├── vite.config.js
    ├── index.html
    └── src/
        ├── api/                  接口封装
        ├── router/               路由与权限守卫
        ├── stores/               Pinia 登录状态
        ├── utils/                字典常量
        └── views/                登录、注册、布局、工单、设备、用户、角色
```
