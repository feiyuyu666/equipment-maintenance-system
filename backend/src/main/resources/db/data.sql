-- =============================================================
-- 工业设备运维工单管理系统 - 种子数据（H2 / MySQL 兼容）
-- 演示账号（密码均为 BCrypt 哈希存储）：
--   admin    / admin123     超级管理员
--   manager  / manager123   运维主管
--   tech     / tech123      维修工程师
--   tech2    / tech123      维修工程师
--   operator / operator123  设备操作员
-- =============================================================

-- 用户（密码为 BCrypt 加密结果）
INSERT INTO sys_user (id, username, password, nickname, email, status) VALUES
(1, 'admin',    '$2b$10$Pcj7Bmj2QhnJgq.42WRYgOFKp4nyidInBOJXcLlkmOB3Cep6ttiUq', '系统管理员', 'admin@wzut.edu.cn',    1),
(2, 'manager',  '$2b$10$UNbpA6UVwbxCR24mZyE1x.wwBl56PxGXyePkiiN41AJMCMuIam7CO', '王主管',     'manager@wzut.edu.cn',  1),
(3, 'tech',     '$2b$10$NyEHfjkzQkxIVchsryFQ7.tfnik1Mcql2/2JLnqybHjWlkljcqdai', '李工',       'tech@wzut.edu.cn',     1),
(4, 'operator', '$2b$10$WHoDmxCesT0vf.PZSuPr/emFWRbQlxFuK05gLshu4bBQr1divTDha', '张操作员',   'operator@wzut.edu.cn', 1),
(5, 'tech2',    '$2b$10$NyEHfjkzQkxIVchsryFQ7.tfnik1Mcql2/2JLnqybHjWlkljcqdai', '赵工',       'tech2@wzut.edu.cn',    1);

-- 角色（4 个角色，满足至少 3 个的要求）
INSERT INTO sys_role (id, code, name, description) VALUES
(1, 'SUPER_ADMIN', '超级管理员', '拥有系统全部权限，负责用户与角色管理'),
(2, 'OPS_MANAGER', '运维主管',   '负责设备台账维护、工单审批、指派与验收'),
(3, 'TECHNICIAN',  '维修工程师', '接单、维修并填写维修结果'),
(4, 'OPERATOR',    '设备操作员', '设备报修、提交工单，只能操作自己创建的工单');

-- 权限（接口/操作级）
INSERT INTO sys_permission (id, code, name, type, description) VALUES
(1,  'device:list',              '查看设备',     'API', '查询设备列表与详情'),
(2,  'device:create',            '新增设备',     'API', '新增设备台账'),
(3,  'device:update',            '修改设备',     'API', '修改设备信息'),
(4,  'device:delete',            '删除设备',     'API', '删除设备'),
(5,  'workorder:list',           '查看工单',     'API', '查询工单列表、详情与流转日志'),
(6,  'workorder:create',         '创建工单',     'API', '创建维修工单'),
(7,  'workorder:update',         '修改工单',     'API', '修改自己的草稿/被驳回工单'),
(8,  'workorder:delete',         '删除工单',     'API', '删除自己的草稿/被驳回工单'),
(9,  'workorder:submit',         '提交工单',     'API', '提交/重新提交工单'),
(10, 'workorder:approve',        '审批工单',     'API', '审批通过或驳回工单'),
(11, 'workorder:assign',         '指派工单',     'API', '指派维修工程师'),
(12, 'workorder:process',        '开始维修',     'API', '接单并开始维修'),
(13, 'workorder:complete',       '完成维修',     'API', '填写维修结果并完成工单'),
(14, 'workorder:close',          '验收关闭',     'API', '验收并关闭工单'),
(15, 'user:list',                '查看用户',     'API', '查询用户列表与详情'),
(16, 'user:create',              '新增用户',     'API', '创建系统用户'),
(17, 'user:update',              '修改用户',     'API', '修改用户信息、启用/禁用'),
(18, 'user:delete',              '删除用户',     'API', '删除系统用户'),
(19, 'user:assign-role',         '分配角色',     'API', '给用户分配角色'),
(20, 'role:list',                '查看角色',     'API', '查询角色列表'),
(21, 'role:create',              '新增角色',     'API', '创建角色'),
(22, 'role:update',              '修改角色',     'API', '修改角色信息'),
(23, 'role:delete',              '删除角色',     'API', '删除角色'),
(24, 'role:assign-permission',   '分配权限',     'API', '给角色分配权限'),
(25, 'permission:list',          '查看权限',     'API', '查询系统全部权限');

-- 用户-角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 3);

-- 角色-权限关联：超级管理员拥有全部权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

-- 运维主管：设备全部 + 工单查看/创建/修改/审批/指派/关闭 + 查看用户（用于选择工程师）
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(2, 1), (2, 2), (2, 3), (2, 4),
(2, 5), (2, 6), (2, 7), (2, 10), (2, 11), (2, 14), (2, 15);

-- 维修工程师：查看设备、查看工单、开始维修、完成维修
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(3, 1), (3, 5), (3, 12), (3, 13);

-- 设备操作员：查看设备、工单查看/创建/修改/删除/提交
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(4, 1), (4, 5), (4, 6), (4, 7), (4, 8), (4, 9);

-- 设备台账
INSERT INTO device (id, device_code, device_name, device_type, location, status, remark, created_by) VALUES
(1, 'DEV-CNC-001', '数控机床 A',   '数控机床',   '一号车间 A 区', 'RUNNING',     '2023 年购入，主轴功率 15kW', 2),
(2, 'DEV-CNC-002', '数控机床 B',   '数控机床',   '一号车间 A 区', 'FAULT',       '主轴异响，已报修',           2),
(3, 'DEV-AGV-001', 'AGV 搬运小车', 'AGV 小车',   '立体仓库',      'RUNNING',     '载重 500kg',                 2),
(4, 'DEV-PLC-001', 'PLC 控制柜',   'PLC 控制柜', '二号车间配电间', 'MAINTENANCE', '季度维保中',                 2),
(5, 'DEV-ROB-001', '六轴机器人',   '工业机器人', '二号车间 B 区', 'RUNNING',     '焊接工位使用',               2),
(6, 'DEV-CNC-003', '数控机床 C',   '数控机床',   '三号车间',      'STOPPED',     '待搬迁',                     2);

-- 维修工单（覆盖不同状态，便于演示）
INSERT INTO work_order (id, order_no, device_id, title, description, priority, status, created_by, assigned_to, result, created_at, updated_at) VALUES
(1, 'WO2026120109001', 1, '主轴异响需要检修',     '运行过程中主轴出现规律性异响，转速超过 3000 转/分时明显。', 'HIGH',   'DRAFT',       4, NULL, NULL, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
(2, 'WO2026120209301', 2, '数控机床 B 无法启动',   '按下启动按钮无反应，电源指示灯正常。',                     'HIGH',   'PENDING',     4, NULL, NULL, '2026-12-02 09:30:00', '2026-12-02 09:40:00'),
(3, 'WO2026120310151', 4, '控制柜散热风扇故障',   '控制柜内温度偏高，散热风扇不转。',                         'MEDIUM', 'APPROVED',    4, 3,    NULL, '2026-12-03 10:15:00', '2026-12-03 10:30:00'),
(4, 'WO2026120414201', 5, '机器人焊枪送丝不畅',   '焊接过程中送丝不稳定，出现断弧。',                         'MEDIUM', 'IN_PROGRESS', 4, 3,    NULL, '2026-12-04 14:20:00', '2026-12-04 15:00:00'),
(5, 'WO2026120510301', 3, 'AGV 小车行走出轨',     '沿磁条行走时偏离路线，需要重新校准导航参数。',             'LOW',    'COMPLETED',   4, 5,    '重新校准磁导航传感器，试运行 30 分钟正常。', '2026-12-05 10:30:00', '2026-12-06 16:00:00'),
(6, 'WO2026112811001', 6, '设备搬迁前安全检查',   '设备搬迁前进行安全检查并断电。',                           'LOW',    'CLOSED',      2, 5,    '已完成断电与安全检查，设备处于停机状态。',   '2026-11-28 11:00:00', '2026-11-29 09:00:00'),
(7, 'WO2026120615001', 1, '冷却液泄漏',           '冷却液管路接头渗漏。',                                     'MEDIUM', 'REJECTED',    4, NULL, NULL, '2026-12-06 15:00:00', '2026-12-06 15:20:00');

-- 工单流转日志
INSERT INTO work_order_log (work_order_id, from_status, to_status, action, operator_id, remark, created_at) VALUES
(2, NULL,          'DRAFT',       'CREATE',   4, '创建工单',                        '2026-12-02 09:30:00'),
(2, 'DRAFT',       'PENDING',     'SUBMIT',   4, '已提交，请主管审批',              '2026-12-02 09:40:00'),
(3, NULL,          'DRAFT',       'CREATE',   4, '创建工单',                        '2026-12-03 10:15:00'),
(3, 'DRAFT',       'PENDING',     'SUBMIT',   4, '已提交',                          '2026-12-03 10:20:00'),
(3, 'PENDING',     'APPROVED',    'APPROVE',  2, '审批通过，请安排维修',            '2026-12-03 10:30:00'),
(3, 'APPROVED',    'APPROVED',    'ASSIGN',   2, '指派给 李工：尽快处理',           '2026-12-03 10:35:00'),
(4, NULL,          'DRAFT',       'CREATE',   4, '创建工单',                        '2026-12-04 14:20:00'),
(4, 'DRAFT',       'PENDING',     'SUBMIT',   4, '已提交',                          '2026-12-04 14:30:00'),
(4, 'PENDING',     'APPROVED',    'APPROVE',  2, '审批通过',                        '2026-12-04 14:50:00'),
(4, 'APPROVED',    'IN_PROGRESS', 'START',    3, '已接单，开始排查',                '2026-12-04 15:00:00'),
(5, NULL,          'DRAFT',       'CREATE',   4, '创建工单',                        '2026-12-05 10:30:00'),
(5, 'DRAFT',       'PENDING',     'SUBMIT',   4, '已提交',                          '2026-12-05 10:40:00'),
(5, 'PENDING',     'APPROVED',    'APPROVE',  2, '审批通过',                        '2026-12-05 11:00:00'),
(5, 'APPROVED',    'APPROVED',    'ASSIGN',   2, '指派给 赵工',                     '2026-12-05 11:05:00'),
(5, 'APPROVED',    'IN_PROGRESS', 'START',    5, '已接单',                          '2026-12-05 13:00:00'),
(5, 'IN_PROGRESS', 'COMPLETED',   'COMPLETE', 5, '重新校准磁导航传感器，试运行 30 分钟正常。', '2026-12-06 16:00:00'),
(6, NULL,          'DRAFT',       'CREATE',   2, '创建工单',                        '2026-11-28 11:00:00'),
(6, 'DRAFT',       'PENDING',     'SUBMIT',   2, '已提交',                          '2026-11-28 11:10:00'),
(6, 'PENDING',     'APPROVED',    'APPROVE',  1, '审批通过',                        '2026-11-28 11:20:00'),
(6, 'APPROVED',    'IN_PROGRESS', 'START',    5, '已接单',                          '2026-11-28 14:00:00'),
(6, 'IN_PROGRESS', 'COMPLETED',   'COMPLETE', 5, '已完成断电与安全检查。',          '2026-11-28 17:00:00'),
(6, 'COMPLETED',   'CLOSED',      'CLOSE',    2, '验收通过，关闭工单',              '2026-11-29 09:00:00'),
(7, NULL,          'DRAFT',       'CREATE',   4, '创建工单',                        '2026-12-06 15:00:00'),
(7, 'DRAFT',       'PENDING',     'SUBMIT',   4, '已提交',                          '2026-12-06 15:05:00'),
(7, 'PENDING',     'REJECTED',    'REJECT',   2, '请补充泄漏位置照片后再提交',      '2026-12-06 15:20:00');

-- 由于种子数据写入了固定主键，需把自增序列调整到更大值，避免后续新增数据主键冲突
ALTER TABLE sys_user ALTER COLUMN id RESTART WITH 100;
ALTER TABLE sys_role ALTER COLUMN id RESTART WITH 100;
ALTER TABLE sys_permission ALTER COLUMN id RESTART WITH 100;
ALTER TABLE device ALTER COLUMN id RESTART WITH 100;
ALTER TABLE work_order ALTER COLUMN id RESTART WITH 100;
