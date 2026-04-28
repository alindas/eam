-- =============================================================
-- EAM智维管理系统 - 数据库初始化脚本（第一阶段）
-- 数据库名：eam_db
-- 字符集：utf8mb4（支持中文和emoji）
-- =============================================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS eam_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE eam_db;

-- =============================================================
-- 1. 部门表（sys_dept）
-- 采用树形结构，通过 parent_id 实现父子关系
-- 例如：总公司 → 技术部 → 前端组
-- =============================================================
DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    dept_id       BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '部门ID（主键，自增）',
    parent_id     BIGINT       DEFAULT 0                COMMENT '父部门ID（0表示顶级部门）',
    dept_name     VARCHAR(50)  NOT NULL                 COMMENT '部门名称',
    leader        VARCHAR(50)  DEFAULT NULL             COMMENT '部门负责人',
    phone         VARCHAR(20)  DEFAULT NULL             COMMENT '联系电话',
    email         VARCHAR(100) DEFAULT NULL             COMMENT '邮箱',
    order_num     INT          DEFAULT 0                COMMENT '显示顺序（数字越小越靠前）',
    status        CHAR(1)      DEFAULT '0'              COMMENT '状态（0正常 1停用）',
    del_flag      CHAR(1)      DEFAULT '0'              COMMENT '删除标志（0存在 1已删除）',
    create_by     VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by     VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    update_time   DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark        VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (dept_id)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='部门表';

-- 插入默认部门数据
INSERT INTO sys_dept VALUES (1, 0, '智维科技', '管理员', '13800000000', 'admin@eam.com', 0, '0', '0', 'admin', NOW(), NULL, NULL, '总公司');
INSERT INTO sys_dept VALUES (2, 1, '技术部',   NULL, NULL, NULL, 1, '0', '0', 'admin', NOW(), NULL, NULL, '技术研发部门');
INSERT INTO sys_dept VALUES (3, 1, '设备部',   NULL, NULL, NULL, 2, '0', '0', 'admin', NOW(), NULL, NULL, '设备管理部门');
INSERT INTO sys_dept VALUES (4, 1, '财务部',   NULL, NULL, NULL, 3, '0', '0', 'admin', NOW(), NULL, NULL, '财务管理部门');

-- =============================================================
-- 2. 用户表（sys_user）
-- 存储系统用户的基本信息和登录凭证
-- =============================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    user_id       BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '用户ID（主键）',
    dept_id       BIGINT       DEFAULT NULL             COMMENT '所属部门ID',
    username      VARCHAR(50)  NOT NULL                 COMMENT '用户名（登录账号，唯一）',
    password      VARCHAR(200) NOT NULL                 COMMENT '密码（BCrypt加密存储，不存明文）',
    nickname      VARCHAR(50)  DEFAULT NULL             COMMENT '用户昵称',
    email         VARCHAR(100) DEFAULT NULL             COMMENT '邮箱',
    phone         VARCHAR(20)  DEFAULT NULL             COMMENT '手机号',
    sex           CHAR(1)      DEFAULT '2'              COMMENT '性别（0男 1女 2未知）',
    avatar        VARCHAR(500) DEFAULT NULL             COMMENT '头像URL',
    status        CHAR(1)      DEFAULT '0'              COMMENT '状态（0正常 1停用）',
    del_flag      CHAR(1)      DEFAULT '0'              COMMENT '删除标志（0存在 1已删除）',
    login_ip      VARCHAR(128) DEFAULT NULL             COMMENT '最后登录IP',
    login_date    DATETIME     DEFAULT NULL             COMMENT '最后登录时间',
    create_by     VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by     VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    update_time   DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark        VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_username (username)                   -- 用户名唯一索引
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='用户表';

-- 插入默认管理员（密码是 admin123 经过BCrypt加密后的值）
INSERT INTO sys_user VALUES (1, 1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '超级管理员', 'admin@eam.com', '13800000000', '0', NULL, '0', '0', '127.0.0.1', NOW(), 'admin', NOW(), NULL, NULL, '系统管理员');

-- =============================================================
-- 3. 角色表（sys_role）
-- RBAC模型中的角色定义
-- =============================================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    role_id       BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '角色ID（主键）',
    role_name     VARCHAR(50)  NOT NULL                 COMMENT '角色名称',
    role_key      VARCHAR(100) NOT NULL                 COMMENT '角色权限字符（如：admin、asset_manager）',
    order_num     INT          DEFAULT 0                COMMENT '显示顺序',
    data_scope    CHAR(1)      DEFAULT '1'              COMMENT '数据权限范围（1全部 2自定义 3本部门 4本部门及以下）',
    status        CHAR(1)      DEFAULT '0'              COMMENT '状态（0正常 1停用）',
    del_flag      CHAR(1)      DEFAULT '0'              COMMENT '删除标志（0存在 1已删除）',
    create_by     VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by     VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    update_time   DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark        VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (role_id)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='角色表';

-- 插入默认角色
INSERT INTO sys_role VALUES (1, '系统管理员',   'admin',           0, '1', '0', '0', 'admin', NOW(), NULL, NULL, '拥有所有权限');
INSERT INTO sys_role VALUES (2, '资产管理员',   'asset_manager',   1, '3', '0', '0', 'admin', NOW(), NULL, NULL, '负责资产管理');
INSERT INTO sys_role VALUES (3, '点检员',       'inspector',       2, '3', '0', '0', 'admin', NOW(), NULL, NULL, '负责设备点检');
INSERT INTO sys_role VALUES (4, '维修工程师',   'repair_engineer', 3, '3', '0', '0', 'admin', NOW(), NULL, NULL, '负责设备维修');
INSERT INTO sys_role VALUES (5, '财务人员',     'finance',         4, '3', '0', '0', 'admin', NOW(), NULL, NULL, '负责资产财务');
INSERT INTO sys_role VALUES (6, '查看者',       'viewer',          5, '1', '0', '0', 'admin', NOW(), NULL, NULL, '只能查看数据');

-- =============================================================
-- 4. 菜单权限表（sys_menu）
-- 同时管理菜单和按钮权限，采用树形结构
-- menu_type: M=目录, C=菜单, F=按钮
-- =============================================================
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    menu_id       BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '菜单ID（主键）',
    menu_name     VARCHAR(50)  NOT NULL                 COMMENT '菜单名称',
    parent_id     BIGINT       DEFAULT 0                COMMENT '父菜单ID（0表示顶级菜单）',
    order_num     INT          DEFAULT 0                COMMENT '显示顺序',
    path          VARCHAR(200) DEFAULT NULL             COMMENT '路由地址（前端路由路径）',
    component     VARCHAR(255) DEFAULT NULL             COMMENT '组件路径（前端组件路径）',
    menu_type     CHAR(1)      NOT NULL                 COMMENT '菜单类型（M目录 C菜单 F按钮）',
    perms         VARCHAR(100) DEFAULT NULL             COMMENT '权限标识（如：system:user:list）',
    icon          VARCHAR(100) DEFAULT '#'              COMMENT '菜单图标',
    visible       CHAR(1)      DEFAULT '0'              COMMENT '是否可见（0可见 1隐藏）',
    status        CHAR(1)      DEFAULT '0'              COMMENT '状态（0正常 1停用）',
    create_by     VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by     VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    update_time   DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark        VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (menu_id)
) ENGINE=InnoDB AUTO_INCREMENT=1000 COMMENT='菜单权限表';

-- ----- 一级目录 -----
INSERT INTO sys_menu VALUES (1, '系统管理', 0, 1, 'system',     NULL, 'M', NULL, 'setting',   '0', '0', 'admin', NOW(), NULL, NULL, '系统管理目录');
INSERT INTO sys_menu VALUES (2, '资产管理', 0, 2, 'asset',      NULL, 'M', NULL, 'box',       '0', '0', 'admin', NOW(), NULL, NULL, '资产管理目录');
INSERT INTO sys_menu VALUES (3, '点检管理', 0, 3, 'inspection', NULL, 'M', NULL, 'check',     '0', '0', 'admin', NOW(), NULL, NULL, '点检管理目录');

-- ----- 系统管理子菜单 -----
INSERT INTO sys_menu VALUES (100, '用户管理', 1, 1, 'user',     'system/user/index',     'C', 'system:user:list',     'user',   '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (101, '角色管理', 1, 2, 'role',     'system/role/index',     'C', 'system:role:list',     'peoples', '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (102, '菜单管理', 1, 3, 'menu',     'system/menu/index',     'C', 'system:menu:list',     'tree',   '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (103, '部门管理', 1, 4, 'dept',     'system/dept/index',     'C', 'system:dept:list',     'tree',   '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (104, '字典管理', 1, 5, 'dict',     'system/dict/index',     'C', 'system:dict:list',     'dict',   '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (105, '员工管理', 1, 6, 'employee', 'system/employee/index', 'C', 'system:employee:list', 'people', '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (106, '系统配置', 1, 7, 'config',   'system/config/index',   'C', 'system:config:list',   'edit',   '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (107, '操作日志', 1, 8, 'operlog',  'system/operlog/index',  'C', 'system:operlog:list',  'log',    '0', '0', 'admin', NOW(), NULL, NULL, NULL);

-- ----- 用户管理按钮权限 -----
INSERT INTO sys_menu VALUES (1001, '用户查询', 100, 1, NULL, NULL, 'F', 'system:user:query',  NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1002, '用户新增', 100, 2, NULL, NULL, 'F', 'system:user:add',    NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1003, '用户修改', 100, 3, NULL, NULL, 'F', 'system:user:edit',   NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1004, '用户删除', 100, 4, NULL, NULL, 'F', 'system:user:remove', NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);

-- ----- 角色管理按钮权限 -----
INSERT INTO sys_menu VALUES (1005, '角色查询', 101, 1, NULL, NULL, 'F', 'system:role:query',  NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1006, '角色新增', 101, 2, NULL, NULL, 'F', 'system:role:add',    NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1007, '角色修改', 101, 3, NULL, NULL, 'F', 'system:role:edit',   NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1008, '角色删除', 101, 4, NULL, NULL, 'F', 'system:role:remove', NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);

-- ----- 菜单管理按钮权限 -----
INSERT INTO sys_menu VALUES (1009, '菜单查询', 102, 1, NULL, NULL, 'F', 'system:menu:query',  NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1010, '菜单新增', 102, 2, NULL, NULL, 'F', 'system:menu:add',    NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1011, '菜单修改', 102, 3, NULL, NULL, 'F', 'system:menu:edit',   NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1012, '菜单删除', 102, 4, NULL, NULL, 'F', 'system:menu:remove', NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);

-- ----- 部门管理按钮权限 -----
INSERT INTO sys_menu VALUES (1013, '部门查询', 103, 1, NULL, NULL, 'F', 'system:dept:query',  NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1014, '部门新增', 103, 2, NULL, NULL, 'F', 'system:dept:add',    NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1015, '部门修改', 103, 3, NULL, NULL, 'F', 'system:dept:edit',   NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1016, '部门删除', 103, 4, NULL, NULL, 'F', 'system:dept:remove', NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);

-- ----- 字典管理按钮权限 -----
INSERT INTO sys_menu VALUES (1017, '字典查询', 104, 1, NULL, NULL, 'F', 'system:dict:query',  NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1018, '字典新增', 104, 2, NULL, NULL, 'F', 'system:dict:add',    NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1019, '字典修改', 104, 3, NULL, NULL, 'F', 'system:dict:edit',   NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (1020, '字典删除', 104, 4, NULL, NULL, 'F', 'system:dict:remove', NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);

-- =============================================================
-- 5. 用户-角色关联表（sys_user_role）
-- 多对多关系的中间表：一个用户可以有多个角色
-- =============================================================
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    user_id   BIGINT NOT NULL COMMENT '用户ID',
    role_id   BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id)              -- 联合主键
) ENGINE=InnoDB COMMENT='用户-角色关联表';

-- admin用户分配管理员角色
INSERT INTO sys_user_role VALUES (1, 1);

-- =============================================================
-- 6. 角色-菜单关联表（sys_role_menu）
-- 多对多关系的中间表：一个角色可以有多个菜单权限
-- =============================================================
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    role_id   BIGINT NOT NULL COMMENT '角色ID',
    menu_id   BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id)              -- 联合主键
) ENGINE=InnoDB COMMENT='角色-菜单关联表';

-- 给管理员角色分配所有菜单权限
INSERT INTO sys_role_menu VALUES (1, 1), (1, 2), (1, 3);
INSERT INTO sys_role_menu VALUES (1, 100), (1, 101), (1, 102), (1, 103), (1, 104), (1, 105), (1, 106), (1, 107);
INSERT INTO sys_role_menu VALUES (1, 1001), (1, 1002), (1, 1003), (1, 1004);
INSERT INTO sys_role_menu VALUES (1, 1005), (1, 1006), (1, 1007), (1, 1008);
INSERT INTO sys_role_menu VALUES (1, 1009), (1, 1010), (1, 1011), (1, 1012);
INSERT INTO sys_role_menu VALUES (1, 1013), (1, 1014), (1, 1015), (1, 1016);
INSERT INTO sys_role_menu VALUES (1, 1017), (1, 1018), (1, 1019), (1, 1020);

-- =============================================================
-- 7. 字典类型表（sys_dict_type）
-- 字典是一种常用的设计模式，将可枚举的值存储在数据库中
-- 方便前端展示下拉框选项，且可以动态修改
-- =============================================================
DROP TABLE IF EXISTS sys_dict_type;
CREATE TABLE sys_dict_type (
    dict_id       BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '字典类型ID',
    dict_name     VARCHAR(100) NOT NULL                 COMMENT '字典名称',
    dict_type     VARCHAR(100) NOT NULL                 COMMENT '字典类型编码（唯一标识）',
    status        CHAR(1)      DEFAULT '0'              COMMENT '状态（0正常 1停用）',
    create_by     VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by     VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    update_time   DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark        VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (dict_id),
    UNIQUE KEY uk_dict_type (dict_type)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='字典类型表';

-- 插入默认字典类型
INSERT INTO sys_dict_type VALUES (1,  '用户性别',   'sys_user_sex',      '0', 'admin', NOW(), NULL, NULL, '用户性别列表');
INSERT INTO sys_dict_type VALUES (2,  '系统状态',   'sys_normal_status',  '0', 'admin', NOW(), NULL, NULL, '通用状态列表');
INSERT INTO sys_dict_type VALUES (3,  '资产类别',   'asset_category',    '0', 'admin', NOW(), NULL, NULL, '资产类别');
INSERT INTO sys_dict_type VALUES (4,  '资产状态',   'asset_status',      '0', 'admin', NOW(), NULL, NULL, '资产状态');
INSERT INTO sys_dict_type VALUES (5,  '点检类型',   'inspection_type',   '0', 'admin', NOW(), NULL, NULL, '点检类型');
INSERT INTO sys_dict_type VALUES (6,  '维修级别',   'repair_level',      '0', 'admin', NOW(), NULL, NULL, '维修级别');
INSERT INTO sys_dict_type VALUES (7,  '预警级别',   'alert_level',       '0', 'admin', NOW(), NULL, NULL, '预警级别');

-- =============================================================
-- 8. 字典数据表（sys_dict_data）
-- 存储每种字典类型下的具体选项值
-- =============================================================
DROP TABLE IF EXISTS sys_dict_data;
CREATE TABLE sys_dict_data (
    dict_code     BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '字典数据ID',
    dict_sort     INT          DEFAULT 0                COMMENT '排序',
    dict_label    VARCHAR(100) NOT NULL                 COMMENT '字典标签（显示文本）',
    dict_value    VARCHAR(100) NOT NULL                 COMMENT '字典值（实际存储值）',
    dict_type     VARCHAR(100) NOT NULL                 COMMENT '所属字典类型编码',
    css_class     VARCHAR(100) DEFAULT NULL             COMMENT '样式类名（前端用）',
    list_class    VARCHAR(100) DEFAULT NULL             COMMENT '表格回显样式',
    is_default    CHAR(1)      DEFAULT 'N'              COMMENT '是否默认（Y是 N否）',
    status        CHAR(1)      DEFAULT '0'              COMMENT '状态（0正常 1停用）',
    create_by     VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by     VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    update_time   DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark        VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (dict_code)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='字典数据表';

-- 用户性别
INSERT INTO sys_dict_data VALUES (1, 1, '男',   '0', 'sys_user_sex', NULL, NULL, 'Y', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (2, 2, '女',   '1', 'sys_user_sex', NULL, NULL, 'N', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (3, 3, '未知', '2', 'sys_user_sex', NULL, NULL, 'N', '0', 'admin', NOW(), NULL, NULL, NULL);
-- 通用状态
INSERT INTO sys_dict_data VALUES (4, 1, '正常', '0', 'sys_normal_status', NULL, 'primary', 'Y', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (5, 2, '停用', '1', 'sys_normal_status', NULL, 'danger',  'N', '0', 'admin', NOW(), NULL, NULL, NULL);
-- 资产类别
INSERT INTO sys_dict_data VALUES (6, 1, '设备类', '1', 'asset_category', NULL, NULL, 'Y', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (7, 2, '房产类', '2', 'asset_category', NULL, NULL, 'N', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (8, 3, '车辆类', '3', 'asset_category', NULL, NULL, 'N', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (9, 4, '办公类', '4', 'asset_category', NULL, NULL, 'N', '0', 'admin', NOW(), NULL, NULL, NULL);
-- 资产状态
INSERT INTO sys_dict_data VALUES (10, 1, '在用',   '1', 'asset_status', NULL, 'success', 'Y', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (11, 2, '闲置',   '2', 'asset_status', NULL, 'info',    'N', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (12, 3, '维修中', '3', 'asset_status', NULL, 'warning', 'N', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (13, 4, '已报废', '4', 'asset_status', NULL, 'danger',  'N', '0', 'admin', NOW(), NULL, NULL, NULL);
-- 点检类型
INSERT INTO sys_dict_data VALUES (14, 1, '日常点检', '1', 'inspection_type', NULL, NULL, 'Y', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (15, 2, '月度点检', '2', 'inspection_type', NULL, NULL, 'N', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (16, 3, '年度点检', '3', 'inspection_type', NULL, NULL, 'N', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (17, 4, '专项点检', '4', 'inspection_type', NULL, NULL, 'N', '0', 'admin', NOW(), NULL, NULL, NULL);
-- 维修级别
INSERT INTO sys_dict_data VALUES (18, 1, '小修', '1', 'repair_level', NULL, 'info',    'Y', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (19, 2, '中修', '2', 'repair_level', NULL, 'warning', 'N', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (20, 3, '大修', '3', 'repair_level', NULL, 'danger',  'N', '0', 'admin', NOW(), NULL, NULL, NULL);
-- 预警级别
INSERT INTO sys_dict_data VALUES (21, 1, '正常', '1', 'alert_level', NULL, 'success', 'Y', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (22, 2, '注意', '2', 'alert_level', NULL, 'info',    'N', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (23, 3, '警告', '3', 'alert_level', NULL, 'warning', 'N', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (24, 4, '严重', '4', 'alert_level', NULL, 'danger',  'N', '0', 'admin', NOW(), NULL, NULL, NULL);

-- =============================================================
-- 9. 员工表（sys_employee）
-- 员工信息维护，与用户表关联但不完全等同
-- 一个员工可能对应一个系统用户，也可能没有账号
-- =============================================================
DROP TABLE IF EXISTS sys_employee;
CREATE TABLE sys_employee (
    employee_id   BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '员工ID',
    user_id       BIGINT       DEFAULT NULL             COMMENT '关联的用户ID（可为空，表示暂无系统账号）',
    dept_id       BIGINT       DEFAULT NULL             COMMENT '所属部门ID',
    emp_name      VARCHAR(50)  NOT NULL                 COMMENT '员工姓名',
    emp_code      VARCHAR(50)  DEFAULT NULL             COMMENT '工号',
    position      VARCHAR(50)  DEFAULT NULL             COMMENT '岗位',
    phone         VARCHAR(20)  DEFAULT NULL             COMMENT '联系电话',
    email         VARCHAR(100) DEFAULT NULL             COMMENT '邮箱',
    skill_tags    VARCHAR(500) DEFAULT NULL             COMMENT '技能标签（逗号分隔，如：电工,机修,焊工）',
    status        CHAR(1)      DEFAULT '0'              COMMENT '状态（0在职 1离职）',
    del_flag      CHAR(1)      DEFAULT '0'              COMMENT '删除标志（0存在 1已删除）',
    create_by     VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by     VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    update_time   DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark        VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (employee_id)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='员工表';

-- =============================================================
-- 10. 操作日志表（sys_oper_log）
-- 记录用户的操作行为，用于审计和追踪
-- =============================================================
DROP TABLE IF EXISTS sys_oper_log;
CREATE TABLE sys_oper_log (
    oper_id       BIGINT        NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    title         VARCHAR(50)   DEFAULT NULL            COMMENT '操作模块',
    business_type INT           DEFAULT 0               COMMENT '业务类型（0查询 1新增 2修改 3删除 4导出）',
    method        VARCHAR(200)  DEFAULT NULL            COMMENT '调用方法（类名.方法名）',
    request_method VARCHAR(10)  DEFAULT NULL            COMMENT 'HTTP请求方式（GET/POST/PUT/DELETE）',
    oper_name     VARCHAR(50)   DEFAULT NULL            COMMENT '操作人员',
    dept_name     VARCHAR(50)   DEFAULT NULL            COMMENT '操作人所属部门',
    oper_url      VARCHAR(500)  DEFAULT NULL            COMMENT '请求URL',
    oper_ip       VARCHAR(128)  DEFAULT NULL            COMMENT '操作IP',
    oper_param    TEXT          DEFAULT NULL             COMMENT '请求参数',
    json_result   TEXT          DEFAULT NULL             COMMENT '返回结果',
    status        INT           DEFAULT 0               COMMENT '操作状态（0成功 1失败）',
    error_msg     TEXT          DEFAULT NULL             COMMENT '错误信息',
    oper_time     DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    cost_time     BIGINT        DEFAULT 0               COMMENT '耗时（毫秒）',
    PRIMARY KEY (oper_id),
    KEY idx_oper_time (oper_time)                       -- 按时间查询的索引
) ENGINE=InnoDB COMMENT='操作日志表';

-- =============================================================
-- 11. 系统配置表（sys_config）
-- 存储系统级别的参数配置
-- =============================================================
DROP TABLE IF EXISTS sys_config;
CREATE TABLE sys_config (
    config_id     BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '配置ID',
    config_name   VARCHAR(100) NOT NULL                 COMMENT '配置名称',
    config_key    VARCHAR(100) NOT NULL                 COMMENT '配置键名（唯一）',
    config_value  VARCHAR(500) NOT NULL                 COMMENT '配置值',
    config_type   CHAR(1)      DEFAULT 'N'              COMMENT '是否内置（Y内置 N自定义）',
    create_by     VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by     VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    update_time   DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark        VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (config_id),
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='系统配置表';

-- 插入默认系统配置
INSERT INTO sys_config VALUES (1, '分页默认大小',     'sys.page.size',        '10',    'Y', 'admin', NOW(), NULL, NULL, '列表默认每页显示条数');
INSERT INTO sys_config VALUES (2, '登录超时时间(分钟)', 'sys.login.timeout',    '30',    'Y', 'admin', NOW(), NULL, NULL, '用户登录Session超时时间');
INSERT INTO sys_config VALUES (3, '文件存储方式',     'sys.file.storage',     'local', 'Y', 'admin', NOW(), NULL, NULL, '文件存储方式：local本地/oss阿里云');
INSERT INTO sys_config VALUES (4, '文件上传大小限制(MB)', 'sys.file.maxSize',   '10',    'Y', 'admin', NOW(), NULL, NULL, '单个文件最大上传大小');
