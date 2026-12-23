-- =============================================================
-- 工业设备运维工单管理系统 - 建表脚本（MySQL 8，可选）
-- 使用方式见 application-mysql.yml；默认演示使用 H2，无需执行本脚本。
-- =============================================================

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS work_order_log;
DROP TABLE IF EXISTS work_order;
DROP TABLE IF EXISTS device;
DROP TABLE IF EXISTS sys_token_blacklist;
DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_permission;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE sys_user (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username   VARCHAR(50)  NOT NULL COMMENT '登录用户名',
    password   VARCHAR(100) NOT NULL COMMENT 'BCrypt 哈希',
    nickname   VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    email      VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    status     TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用 0 禁用',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统用户表';

CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    code        VARCHAR(50)  NOT NULL COMMENT '角色编码',
    name        VARCHAR(50)  NOT NULL COMMENT '角色名称',
    description VARCHAR(200) DEFAULT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色表';

CREATE TABLE sys_permission (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    code        VARCHAR(60)  NOT NULL COMMENT '权限编码',
    name        VARCHAR(60)  NOT NULL COMMENT '权限名称',
    type        VARCHAR(20)  NOT NULL DEFAULT 'API',
    description VARCHAR(200) DEFAULT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_permission_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '权限表';

CREATE TABLE sys_user_role (
    id      BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_role (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户-角色关联表';

CREATE TABLE sys_role_permission (
    id            BIGINT NOT NULL AUTO_INCREMENT,
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_permission (role_id, permission_id),
    CONSTRAINT fk_role_permission_role FOREIGN KEY (role_id) REFERENCES sys_role (id),
    CONSTRAINT fk_role_permission_permission FOREIGN KEY (permission_id) REFERENCES sys_permission (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色-权限关联表';

CREATE TABLE device (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    device_code VARCHAR(30)  NOT NULL COMMENT '设备编号',
    device_name VARCHAR(50)  NOT NULL COMMENT '设备名称',
    device_type VARCHAR(30)  DEFAULT NULL COMMENT '设备类型',
    location    VARCHAR(100) DEFAULT NULL COMMENT '安装位置',
    status      VARCHAR(20)  NOT NULL DEFAULT 'RUNNING' COMMENT 'RUNNING/STOPPED/FAULT/MAINTENANCE',
    remark      VARCHAR(200) DEFAULT NULL,
    created_by  BIGINT       DEFAULT NULL COMMENT '创建人',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_device_code (device_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '设备台账表';

CREATE TABLE work_order (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    order_no    VARCHAR(30)  NOT NULL COMMENT '工单号',
    device_id   BIGINT       NOT NULL COMMENT '设备 ID',
    title       VARCHAR(60)  NOT NULL,
    description VARCHAR(500) DEFAULT NULL,
    priority    VARCHAR(10)  NOT NULL DEFAULT 'MEDIUM' COMMENT 'LOW/MEDIUM/HIGH',
    status      VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    created_by  BIGINT       NOT NULL COMMENT '报修人',
    assigned_to BIGINT       DEFAULT NULL COMMENT '维修工程师',
    result      VARCHAR(500) DEFAULT NULL COMMENT '维修结果',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_work_order_no (order_no),
    KEY idx_work_order_status (status),
    KEY idx_work_order_created_by (created_by),
    KEY idx_work_order_assigned_to (assigned_to),
    CONSTRAINT fk_work_order_device FOREIGN KEY (device_id) REFERENCES device (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '维修工单表';

CREATE TABLE work_order_log (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    work_order_id BIGINT      NOT NULL,
    from_status   VARCHAR(20) DEFAULT NULL,
    to_status     VARCHAR(20) NOT NULL,
    action        VARCHAR(20) NOT NULL,
    operator_id   BIGINT      NOT NULL,
    remark        VARCHAR(200) DEFAULT NULL,
    created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_work_order_log_order FOREIGN KEY (work_order_id) REFERENCES work_order (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '工单流转日志表';

CREATE TABLE sys_token_blacklist (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    jti        VARCHAR(64) NOT NULL COMMENT 'JWT 唯一标识',
    user_id    BIGINT      NOT NULL,
    expire_at  DATETIME    NOT NULL COMMENT '令牌过期时间',
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_token_jti (jti)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'JWT 黑名单表';
