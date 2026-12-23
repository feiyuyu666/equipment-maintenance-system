-- =============================================================
-- 工业设备运维工单管理系统 - 建表脚本（H2 数据库，MySQL 兼容模式）
-- 说明：启动时由 Spring Boot 自动执行（spring.sql.init.mode=always）
--       每次启动会重建表并写入 data.sql 中的种子数据，方便演示。
-- 表数量：9 张（RBAC 5 张 + 业务 2 张 + 工单日志 1 张 + Token 黑名单 1 张）
-- =============================================================

-- 按依赖关系倒序删除旧表
DROP TABLE IF EXISTS work_order_log;
DROP TABLE IF EXISTS work_order;
DROP TABLE IF EXISTS device;
DROP TABLE IF EXISTS sys_token_blacklist;
DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_permission;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;

-- -------------------------------------------------------------
-- 1. 用户表
-- -------------------------------------------------------------
CREATE TABLE sys_user (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL,               -- 登录用户名
    password   VARCHAR(100) NOT NULL,               -- BCrypt 加盐哈希
    nickname   VARCHAR(50),                         -- 昵称
    email      VARCHAR(100),                        -- 邮箱
    status     TINYINT      NOT NULL DEFAULT 1,     -- 1 启用 / 0 禁用
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_user_username UNIQUE (username)
);

-- -------------------------------------------------------------
-- 2. 角色表
-- -------------------------------------------------------------
CREATE TABLE sys_role (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(50)  NOT NULL,              -- 角色编码，程序判断使用
    name        VARCHAR(50)  NOT NULL,              -- 角色名称
    description VARCHAR(200),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_role_code UNIQUE (code)
);

-- -------------------------------------------------------------
-- 3. 权限表（接口/操作级权限）
-- -------------------------------------------------------------
CREATE TABLE sys_permission (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(60)  NOT NULL,              -- 如 workorder:approve
    name        VARCHAR(60)  NOT NULL,
    type        VARCHAR(20)  NOT NULL DEFAULT 'API',
    description VARCHAR(200),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_permission_code UNIQUE (code)
);

-- -------------------------------------------------------------
-- 4. 用户-角色关联表（支持一个用户多个角色）
-- -------------------------------------------------------------
CREATE TABLE sys_user_role (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    CONSTRAINT uk_sys_user_role UNIQUE (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role (id)
);

-- -------------------------------------------------------------
-- 5. 角色-权限关联表
-- -------------------------------------------------------------
CREATE TABLE sys_role_permission (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    CONSTRAINT uk_sys_role_permission UNIQUE (role_id, permission_id),
    CONSTRAINT fk_role_permission_role FOREIGN KEY (role_id) REFERENCES sys_role (id),
    CONSTRAINT fk_role_permission_permission FOREIGN KEY (permission_id) REFERENCES sys_permission (id)
);

-- -------------------------------------------------------------
-- 6. 设备台账表
-- -------------------------------------------------------------
CREATE TABLE device (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_code VARCHAR(30)  NOT NULL,              -- 设备编号
    device_name VARCHAR(50)  NOT NULL,              -- 设备名称
    device_type VARCHAR(30),                        -- 设备类型
    location    VARCHAR(100),                       -- 安装位置
    status      VARCHAR(20)  NOT NULL DEFAULT 'RUNNING', -- RUNNING/STOPPED/FAULT/MAINTENANCE
    remark      VARCHAR(200),
    created_by  BIGINT,                             -- 创建人（逻辑关联 sys_user.id）
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_device_code UNIQUE (device_code)
);

-- -------------------------------------------------------------
-- 7. 维修工单表（设备 1 : N 工单）
-- -------------------------------------------------------------
CREATE TABLE work_order (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no    VARCHAR(30)  NOT NULL,              -- 工单号
    device_id   BIGINT       NOT NULL,              -- 关联设备
    title       VARCHAR(60)  NOT NULL,
    description VARCHAR(500),
    priority    VARCHAR(10)  NOT NULL DEFAULT 'MEDIUM', -- LOW/MEDIUM/HIGH
    status      VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    created_by  BIGINT       NOT NULL,              -- 报修人（逻辑关联 sys_user.id）
    assigned_to BIGINT,                             -- 维修工程师（逻辑关联 sys_user.id）
    result      VARCHAR(500),                       -- 维修结果
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_work_order_no UNIQUE (order_no),
    CONSTRAINT fk_work_order_device FOREIGN KEY (device_id) REFERENCES device (id)
);

CREATE INDEX idx_work_order_status ON work_order (status);
CREATE INDEX idx_work_order_created_by ON work_order (created_by);
CREATE INDEX idx_work_order_assigned_to ON work_order (assigned_to);

-- -------------------------------------------------------------
-- 8. 工单流转日志表
-- -------------------------------------------------------------
CREATE TABLE work_order_log (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    work_order_id BIGINT      NOT NULL,
    from_status   VARCHAR(20),                      -- 变更前状态
    to_status     VARCHAR(20) NOT NULL,             -- 变更后状态
    action        VARCHAR(20) NOT NULL,             -- SUBMIT/APPROVE/REJECT/ASSIGN/START/COMPLETE/CLOSE
    operator_id   BIGINT      NOT NULL,             -- 操作人
    remark        VARCHAR(200),
    created_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_work_order_log_order FOREIGN KEY (work_order_id) REFERENCES work_order (id)
);

-- -------------------------------------------------------------
-- 9. JWT 黑名单表（退出登录后令牌立即失效）
-- -------------------------------------------------------------
CREATE TABLE sys_token_blacklist (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    jti        VARCHAR(64) NOT NULL,                -- JWT 唯一标识
    user_id    BIGINT      NOT NULL,
    expire_at  TIMESTAMP   NOT NULL,                -- 令牌原始过期时间
    created_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_token_jti UNIQUE (jti)
);
