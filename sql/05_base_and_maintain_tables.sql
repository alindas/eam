-- ============================================================
-- EAM 企业资产管理系统 - 第五阶段建表脚本
-- 基础数据 + 维保管理扩展 + 预警通知
-- ============================================================

-- 使用数据库
USE eam_db;

-- ============================================================
-- 1. 供应商管理表 (base_supplier)
-- 记录设备供应商、配件供应商等信息，为采购和资产管理提供基础数据
-- ============================================================
CREATE TABLE IF NOT EXISTS base_supplier (
    supplier_id     BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '供应商ID（主键，自增）',
    supplier_code   VARCHAR(50)     NOT NULL                 COMMENT '供应商编码（唯一，如 SUP-0001）',
    supplier_name   VARCHAR(200)    NOT NULL                 COMMENT '供应商名称',
    supplier_type   VARCHAR(20)     DEFAULT '1'              COMMENT '供应商类型（1设备供应商 2配件供应商 3服务供应商）',
    contact_person  VARCHAR(50)     DEFAULT NULL             COMMENT '联系人',
    contact_phone   VARCHAR(20)     DEFAULT NULL             COMMENT '联系电话',
    contact_email   VARCHAR(100)    DEFAULT NULL             COMMENT '联系邮箱',
    address         VARCHAR(500)    DEFAULT NULL             COMMENT '地址',
    credit_level    VARCHAR(10)     DEFAULT 'B'              COMMENT '信用等级（A优秀 B良好 C一般 D较差）',
    cooperation_start DATE         DEFAULT NULL             COMMENT '合作开始日期',
    cooperation_end DATE           DEFAULT NULL             COMMENT '合作结束日期',
    bank_name       VARCHAR(100)   DEFAULT NULL             COMMENT '开户银行',
    bank_account    VARCHAR(50)    DEFAULT NULL             COMMENT '银行账号',
    business_license VARCHAR(50)   DEFAULT NULL             COMMENT '营业执照号',
    status          CHAR(1)        DEFAULT '0'              COMMENT '状态（0正常 1停用）',
    create_by       VARCHAR(64)    DEFAULT ''               COMMENT '创建者',
    create_time     DATETIME       DEFAULT NULL             COMMENT '创建时间',
    update_by       VARCHAR(64)    DEFAULT ''               COMMENT '更新者',
    update_time     DATETIME       DEFAULT NULL             COMMENT '更新时间',
    remark          VARCHAR(500)   DEFAULT NULL             COMMENT '备注',
    del_flag        CHAR(1)        DEFAULT '0'              COMMENT '删除标志（0正常 1已删除）',
    PRIMARY KEY (supplier_id),
    UNIQUE KEY uk_supplier_code (supplier_code)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='供应商管理表';

-- ============================================================
-- 2. 位置/存放地点管理表 (base_location)
-- 管理资产的物理存放位置，支持树形层级结构（如：厂区→车间→产线→工位）
-- ============================================================
CREATE TABLE IF NOT EXISTS base_location (
    location_id     BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '位置ID（主键，自增）',
    parent_id       BIGINT          DEFAULT 0                COMMENT '父位置ID（0表示顶级，用于树形结构）',
    location_code   VARCHAR(50)     NOT NULL                 COMMENT '位置编码（唯一，如 LOC-A01-B02）',
    location_name   VARCHAR(200)    NOT NULL                 COMMENT '位置名称',
    location_type   VARCHAR(20)     DEFAULT '1'              COMMENT '位置类型（1厂区 2车间 3产线 4工位 5仓库）',
    area            DECIMAL(10,2)   DEFAULT NULL             COMMENT '面积（平方米）',
    capacity        INT             DEFAULT NULL             COMMENT '可容纳资产数量',
    manager_id      BIGINT          DEFAULT NULL             COMMENT '负责人ID（关联sys_employee）',
    manager_name    VARCHAR(50)     DEFAULT NULL             COMMENT '负责人姓名（冗余字段）',
    sort_order      INT             DEFAULT 0                COMMENT '显示排序',
    status          CHAR(1)         DEFAULT '0'              COMMENT '状态（0正常 1停用）',
    create_by       VARCHAR(64)     DEFAULT ''               COMMENT '创建者',
    create_time     DATETIME        DEFAULT NULL             COMMENT '创建时间',
    update_by       VARCHAR(64)     DEFAULT ''               COMMENT '更新者',
    update_time     DATETIME        DEFAULT NULL             COMMENT '更新时间',
    remark          VARCHAR(500)    DEFAULT NULL             COMMENT '备注',
    del_flag        CHAR(1)         DEFAULT '0'              COMMENT '删除标志（0正常 1已删除）',
    PRIMARY KEY (location_id),
    UNIQUE KEY uk_location_code (location_code)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='位置/存放地点管理表';

-- ============================================================
-- 3. 备件管理表 (base_spare_part)
-- 管理设备维修所需的备件/配件，支持库存管理和预警
-- ============================================================
CREATE TABLE IF NOT EXISTS base_spare_part (
    part_id         BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '备件ID（主键，自增）',
    part_code       VARCHAR(50)     NOT NULL                 COMMENT '备件编码（唯一，如 SP-0001）',
    part_name       VARCHAR(200)    NOT NULL                 COMMENT '备件名称',
    part_category   VARCHAR(20)     DEFAULT NULL             COMMENT '备件分类（关联字典 spare_part_category）',
    model           VARCHAR(100)    DEFAULT NULL             COMMENT '型号规格',
    unit            VARCHAR(20)     DEFAULT '个'             COMMENT '计量单位',
    unit_price      DECIMAL(12,2)   DEFAULT 0.00             COMMENT '单价',
    stock_quantity  INT             DEFAULT 0                COMMENT '库存数量',
    min_stock       INT             DEFAULT 0                COMMENT '最低库存（低于此数量触发预警）',
    max_stock       INT             DEFAULT 9999             COMMENT '最高库存',
    location_id     BIGINT          DEFAULT NULL             COMMENT '存放位置ID（关联base_location）',
    supplier_id     BIGINT          DEFAULT NULL             COMMENT '供应商ID（关联base_supplier）',
    supplier_name   VARCHAR(200)    DEFAULT NULL             COMMENT '供应商名称（冗余字段）',
    applicable_asset VARCHAR(500)   DEFAULT NULL             COMMENT '适用资产类型（说明该备件适用哪些设备）',
    status          CHAR(1)         DEFAULT '0'              COMMENT '状态（0正常 1停用）',
    create_by       VARCHAR(64)     DEFAULT ''               COMMENT '创建者',
    create_time     DATETIME        DEFAULT NULL             COMMENT '创建时间',
    update_by       VARCHAR(64)     DEFAULT ''               COMMENT '更新者',
    update_time     DATETIME        DEFAULT NULL             COMMENT '更新时间',
    remark          VARCHAR(500)    DEFAULT NULL             COMMENT '备注',
    del_flag        CHAR(1)         DEFAULT '0'              COMMENT '删除标志（0正常 1已删除）',
    PRIMARY KEY (part_id),
    UNIQUE KEY uk_part_code (part_code)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='备件管理表';

-- ============================================================
-- 4. 预防性维保计划表 (maintain_plan)
-- 制定周期性维保计划，自动生成维修工单，实现"预防性维护"
-- ============================================================
CREATE TABLE IF NOT EXISTS maintain_plan (
    plan_id         BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '计划ID（主键，自增）',
    plan_code       VARCHAR(50)     NOT NULL                 COMMENT '计划编号（唯一，如 MP-2024-0001）',
    plan_name       VARCHAR(200)    NOT NULL                 COMMENT '计划名称',
    asset_id        BIGINT          NOT NULL                 COMMENT '关联资产ID',
    asset_code      VARCHAR(50)     DEFAULT NULL             COMMENT '资产编码（冗余字段）',
    asset_name      VARCHAR(200)    DEFAULT NULL             COMMENT '资产名称（冗余字段）',
    maintain_type   VARCHAR(20)     DEFAULT '1'              COMMENT '维保类型（1保养 2维修 3润滑 4校准 5更换）',
    cycle_type      VARCHAR(20)     DEFAULT 'month'          COMMENT '周期类型（day天 week周 month月 quarter季 year年）',
    cycle_value     INT             DEFAULT 1                COMMENT '周期值（如每3个月）',
    maintain_content TEXT           DEFAULT NULL             COMMENT '维保内容（详细说明维保步骤和要求）',
    estimated_hours DECIMAL(5,2)    DEFAULT NULL             COMMENT '预计工时（小时）',
    estimated_cost  DECIMAL(12,2)   DEFAULT NULL             COMMENT '预计费用',
    responsible_id  BIGINT          DEFAULT NULL             COMMENT '责任人ID',
    responsible_name VARCHAR(50)    DEFAULT NULL             COMMENT '责任人姓名（冗余字段）',
    last_maintain_time DATETIME     DEFAULT NULL             COMMENT '上次维保时间',
    next_maintain_time DATETIME     DEFAULT NULL             COMMENT '下次维保时间（系统根据周期自动计算）',
    status          CHAR(1)         DEFAULT '0'              COMMENT '状态（0启用 1停用）',
    create_by       VARCHAR(64)     DEFAULT ''               COMMENT '创建者',
    create_time     DATETIME        DEFAULT NULL             COMMENT '创建时间',
    update_by       VARCHAR(64)     DEFAULT ''               COMMENT '更新者',
    update_time     DATETIME        DEFAULT NULL             COMMENT '更新时间',
    remark          VARCHAR(500)    DEFAULT NULL             COMMENT '备注',
    del_flag        CHAR(1)         DEFAULT '0'              COMMENT '删除标志（0正常 1已删除）',
    PRIMARY KEY (plan_id),
    UNIQUE KEY uk_plan_code (plan_code)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='预防性维保计划表';

-- ============================================================
-- 5. 维修知识库表 (maintain_knowledge)
-- 积累维修经验和解决方案，供维修人员参考查阅
-- ============================================================
CREATE TABLE IF NOT EXISTS maintain_knowledge (
    knowledge_id    BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '知识ID（主键，自增）',
    title           VARCHAR(200)    NOT NULL                 COMMENT '标题',
    fault_type      VARCHAR(50)     DEFAULT NULL             COMMENT '故障类型（关联字典 fault_type）',
    asset_category  VARCHAR(50)     DEFAULT NULL             COMMENT '适用资产类别（关联字典 asset_category）',
    fault_symptom   TEXT            DEFAULT NULL             COMMENT '故障现象描述',
    fault_cause     TEXT            DEFAULT NULL             COMMENT '故障原因分析',
    solution        TEXT            NOT NULL                 COMMENT '解决方案',
    prevention      TEXT            DEFAULT NULL             COMMENT '预防措施',
    spare_parts     VARCHAR(500)    DEFAULT NULL             COMMENT '所需备件（逗号分隔的备件编码）',
    difficulty      VARCHAR(10)     DEFAULT '2'              COMMENT '难度等级（1简单 2一般 3复杂 4专家级）',
    view_count      INT             DEFAULT 0                COMMENT '查看次数',
    like_count      INT             DEFAULT 0                COMMENT '点赞次数',
    status          CHAR(1)         DEFAULT '0'              COMMENT '状态（0已发布 1草稿）',
    create_by       VARCHAR(64)     DEFAULT ''               COMMENT '创建者（即作者）',
    create_time     DATETIME        DEFAULT NULL             COMMENT '创建时间',
    update_by       VARCHAR(64)     DEFAULT ''               COMMENT '更新者',
    update_time     DATETIME        DEFAULT NULL             COMMENT '更新时间',
    remark          VARCHAR(500)    DEFAULT NULL             COMMENT '备注',
    del_flag        CHAR(1)         DEFAULT '0'              COMMENT '删除标志（0正常 1已删除）',
    PRIMARY KEY (knowledge_id)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='维修知识库表';

-- ============================================================
-- 6. 系统通知/预警消息表 (sys_notification)
-- 存储系统生成的各类预警消息和通知，实现站内消息功能
-- ============================================================
CREATE TABLE IF NOT EXISTS sys_notification (
    notification_id BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '通知ID（主键，自增）',
    title           VARCHAR(200)    NOT NULL                 COMMENT '通知标题',
    content         TEXT            DEFAULT NULL             COMMENT '通知内容',
    notify_type     VARCHAR(20)     NOT NULL                 COMMENT '通知类型（1资产到期 2点检超期 3维修超时 4库存不足 5维保提醒 6系统通知）',
    level           VARCHAR(10)     DEFAULT '2'              COMMENT '紧急程度（1紧急 2重要 3一般）',
    biz_type        VARCHAR(50)     DEFAULT NULL             COMMENT '关联业务类型（asset/inspect/repair/spare_part/maintain）',
    biz_id          BIGINT          DEFAULT NULL             COMMENT '关联业务ID（如资产ID、任务ID等）',
    sender_id       BIGINT          DEFAULT 0                COMMENT '发送者ID（0表示系统自动发送）',
    receiver_id     BIGINT          NOT NULL                 COMMENT '接收者ID（关联sys_user）',
    is_read         CHAR(1)         DEFAULT '0'              COMMENT '是否已读（0未读 1已读）',
    read_time       DATETIME        DEFAULT NULL             COMMENT '阅读时间',
    create_time     DATETIME        DEFAULT NULL             COMMENT '创建时间（即发送时间）',
    del_flag        CHAR(1)         DEFAULT '0'              COMMENT '删除标志（0正常 1已删除）',
    PRIMARY KEY (notification_id),
    KEY idx_receiver_read (receiver_id, is_read)             -- 按接收者+已读状态查询的联合索引
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='系统通知/预警消息表';


-- ============================================================
-- 字典数据（供前端下拉选择用）
-- ============================================================

-- 供应商类型字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('供应商类型', 'supplier_type', '0', 'admin', NOW(), '供应商类型：设备/配件/服务');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by, create_time)
VALUES (1, '设备供应商', '1', 'supplier_type', '0', 'admin', NOW()),
       (2, '配件供应商', '2', 'supplier_type', '0', 'admin', NOW()),
       (3, '服务供应商', '3', 'supplier_type', '0', 'admin', NOW());

-- 信用等级字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('信用等级', 'credit_level', '0', 'admin', NOW(), '供应商信用等级评定');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by, create_time)
VALUES (1, '优秀', 'A', 'credit_level', '0', 'admin', NOW()),
       (2, '良好', 'B', 'credit_level', '0', 'admin', NOW()),
       (3, '一般', 'C', 'credit_level', '0', 'admin', NOW()),
       (4, '较差', 'D', 'credit_level', '0', 'admin', NOW());

-- 位置类型字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('位置类型', 'location_type', '0', 'admin', NOW(), '资产存放位置的类型层级');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by, create_time)
VALUES (1, '厂区', '1', 'location_type', '0', 'admin', NOW()),
       (2, '车间', '2', 'location_type', '0', 'admin', NOW()),
       (3, '产线', '3', 'location_type', '0', 'admin', NOW()),
       (4, '工位', '4', 'location_type', '0', 'admin', NOW()),
       (5, '仓库', '5', 'location_type', '0', 'admin', NOW());

-- 备件分类字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('备件分类', 'spare_part_category', '0', 'admin', NOW(), '备件的类型分类');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by, create_time)
VALUES (1, '机械零件', '1', 'spare_part_category', '0', 'admin', NOW()),
       (2, '电气元件', '2', 'spare_part_category', '0', 'admin', NOW()),
       (3, '液压气动', '3', 'spare_part_category', '0', 'admin', NOW()),
       (4, '传感器', '4', 'spare_part_category', '0', 'admin', NOW()),
       (5, '润滑油品', '5', 'spare_part_category', '0', 'admin', NOW()),
       (6, '密封件', '6', 'spare_part_category', '0', 'admin', NOW()),
       (7, '其他', '9', 'spare_part_category', '0', 'admin', NOW());

-- 维保类型字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('维保类型', 'maintain_type', '0', 'admin', NOW(), '预防性维保的类型');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by, create_time)
VALUES (1, '保养', '1', 'maintain_type', '0', 'admin', NOW()),
       (2, '维修', '2', 'maintain_type', '0', 'admin', NOW()),
       (3, '润滑', '3', 'maintain_type', '0', 'admin', NOW()),
       (4, '校准', '4', 'maintain_type', '0', 'admin', NOW()),
       (5, '更换', '5', 'maintain_type', '0', 'admin', NOW());

-- 维保周期类型字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('维保周期类型', 'maintain_cycle', '0', 'admin', NOW(), '维保计划的执行周期');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by, create_time)
VALUES (1, '每天', 'day', 'maintain_cycle', '0', 'admin', NOW()),
       (2, '每周', 'week', 'maintain_cycle', '0', 'admin', NOW()),
       (3, '每月', 'month', 'maintain_cycle', '0', 'admin', NOW()),
       (4, '每季度', 'quarter', 'maintain_cycle', '0', 'admin', NOW()),
       (5, '每年', 'year', 'maintain_cycle', '0', 'admin', NOW());

-- 故障类型字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('故障类型', 'fault_type', '0', 'admin', NOW(), '设备故障分类');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by, create_time)
VALUES (1, '机械故障', '1', 'fault_type', '0', 'admin', NOW()),
       (2, '电气故障', '2', 'fault_type', '0', 'admin', NOW()),
       (3, '液压故障', '3', 'fault_type', '0', 'admin', NOW()),
       (4, '控制系统故障', '4', 'fault_type', '0', 'admin', NOW()),
       (5, '传感器故障', '5', 'fault_type', '0', 'admin', NOW()),
       (6, '其他故障', '9', 'fault_type', '0', 'admin', NOW());

-- 知识库难度等级字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('知识库难度', 'knowledge_difficulty', '0', 'admin', NOW(), '维修知识的难度等级');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by, create_time)
VALUES (1, '简单', '1', 'knowledge_difficulty', '0', 'admin', NOW()),
       (2, '一般', '2', 'knowledge_difficulty', '0', 'admin', NOW()),
       (3, '复杂', '3', 'knowledge_difficulty', '0', 'admin', NOW()),
       (4, '专家级', '4', 'knowledge_difficulty', '0', 'admin', NOW());

-- 通知类型字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('通知类型', 'notify_type', '0', 'admin', NOW(), '系统通知/预警消息的类型');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by, create_time)
VALUES (1, '资产到期预警', '1', 'notify_type', '0', 'admin', NOW()),
       (2, '点检超期预警', '2', 'notify_type', '0', 'admin', NOW()),
       (3, '维修超时预警', '3', 'notify_type', '0', 'admin', NOW()),
       (4, '库存不足预警', '4', 'notify_type', '0', 'admin', NOW()),
       (5, '维保提醒', '5', 'notify_type', '0', 'admin', NOW()),
       (6, '系统通知', '6', 'notify_type', '0', 'admin', NOW());

-- 紧急程度字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('紧急程度', 'notify_level', '0', 'admin', NOW(), '通知的紧急程度');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by, create_time)
VALUES (1, '紧急', '1', 'notify_level', '0', 'admin', NOW()),
       (2, '重要', '2', 'notify_level', '0', 'admin', NOW()),
       (3, '一般', '3', 'notify_level', '0', 'admin', NOW());


-- ============================================================
-- 菜单权限（挂在系统菜单树下）
-- ============================================================

-- 基础数据管理（一级菜单）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status, create_by, create_time)
VALUES ('基础数据管理', 0, 5, 'basedata', NULL, 'M', NULL, 'database', '0', 'admin', NOW());

-- 获取基础数据管理菜单ID
SET @basedata_menu_id = LAST_INSERT_ID();

-- 供应商管理（二级菜单）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status, create_by, create_time)
VALUES ('供应商管理', @basedata_menu_id, 1, 'supplier', 'basedata/supplier/index', 'C', 'basedata:supplier:list', 'peoples', '0', 'admin', NOW());
SET @supplier_menu_id = LAST_INSERT_ID();
INSERT INTO sys_menu (menu_name, parent_id, order_num, menu_type, perms, status, create_by, create_time) VALUES
('供应商查询', @supplier_menu_id, 1, 'F', 'basedata:supplier:query', '0', 'admin', NOW()),
('供应商新增', @supplier_menu_id, 2, 'F', 'basedata:supplier:add', '0', 'admin', NOW()),
('供应商修改', @supplier_menu_id, 3, 'F', 'basedata:supplier:edit', '0', 'admin', NOW()),
('供应商删除', @supplier_menu_id, 4, 'F', 'basedata:supplier:remove', '0', 'admin', NOW());

-- 位置管理（二级菜单）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status, create_by, create_time)
VALUES ('位置管理', @basedata_menu_id, 2, 'location', 'basedata/location/index', 'C', 'basedata:location:list', 'tree', '0', 'admin', NOW());
SET @location_menu_id = LAST_INSERT_ID();
INSERT INTO sys_menu (menu_name, parent_id, order_num, menu_type, perms, status, create_by, create_time) VALUES
('位置查询', @location_menu_id, 1, 'F', 'basedata:location:query', '0', 'admin', NOW()),
('位置新增', @location_menu_id, 2, 'F', 'basedata:location:add', '0', 'admin', NOW()),
('位置修改', @location_menu_id, 3, 'F', 'basedata:location:edit', '0', 'admin', NOW()),
('位置删除', @location_menu_id, 4, 'F', 'basedata:location:remove', '0', 'admin', NOW());

-- 备件管理（二级菜单）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status, create_by, create_time)
VALUES ('备件管理', @basedata_menu_id, 3, 'sparepart', 'basedata/sparepart/index', 'C', 'basedata:sparepart:list', 'component', '0', 'admin', NOW());
SET @sparepart_menu_id = LAST_INSERT_ID();
INSERT INTO sys_menu (menu_name, parent_id, order_num, menu_type, perms, status, create_by, create_time) VALUES
('备件查询', @sparepart_menu_id, 1, 'F', 'basedata:sparepart:query', '0', 'admin', NOW()),
('备件新增', @sparepart_menu_id, 2, 'F', 'basedata:sparepart:add', '0', 'admin', NOW()),
('备件修改', @sparepart_menu_id, 3, 'F', 'basedata:sparepart:edit', '0', 'admin', NOW()),
('备件删除', @sparepart_menu_id, 4, 'F', 'basedata:sparepart:remove', '0', 'admin', NOW());

-- 维保管理（一级菜单）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status, create_by, create_time)
VALUES ('维保管理', 0, 6, 'maintain', NULL, 'M', NULL, 'tool', '0', 'admin', NOW());
SET @maintain_menu_id = LAST_INSERT_ID();

-- 维保计划（二级菜单）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status, create_by, create_time)
VALUES ('维保计划', @maintain_menu_id, 1, 'plan', 'maintain/plan/index', 'C', 'maintain:plan:list', 'date', '0', 'admin', NOW());
SET @maintain_plan_menu_id = LAST_INSERT_ID();
INSERT INTO sys_menu (menu_name, parent_id, order_num, menu_type, perms, status, create_by, create_time) VALUES
('维保计划查询', @maintain_plan_menu_id, 1, 'F', 'maintain:plan:query', '0', 'admin', NOW()),
('维保计划新增', @maintain_plan_menu_id, 2, 'F', 'maintain:plan:add', '0', 'admin', NOW()),
('维保计划修改', @maintain_plan_menu_id, 3, 'F', 'maintain:plan:edit', '0', 'admin', NOW()),
('维保计划删除', @maintain_plan_menu_id, 4, 'F', 'maintain:plan:remove', '0', 'admin', NOW()),
('生成维修工单', @maintain_plan_menu_id, 5, 'F', 'maintain:plan:generate', '0', 'admin', NOW());

-- 维修知识库（二级菜单）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status, create_by, create_time)
VALUES ('维修知识库', @maintain_menu_id, 2, 'knowledge', 'maintain/knowledge/index', 'C', 'maintain:knowledge:list', 'documentation', '0', 'admin', NOW());
SET @knowledge_menu_id = LAST_INSERT_ID();
INSERT INTO sys_menu (menu_name, parent_id, order_num, menu_type, perms, status, create_by, create_time) VALUES
('知识库查询', @knowledge_menu_id, 1, 'F', 'maintain:knowledge:query', '0', 'admin', NOW()),
('知识库新增', @knowledge_menu_id, 2, 'F', 'maintain:knowledge:add', '0', 'admin', NOW()),
('知识库修改', @knowledge_menu_id, 3, 'F', 'maintain:knowledge:edit', '0', 'admin', NOW()),
('知识库删除', @knowledge_menu_id, 4, 'F', 'maintain:knowledge:remove', '0', 'admin', NOW());

-- 通知管理（挂在系统管理下）- 先查询系统管理菜单的ID
-- 注：假设系统管理菜单的 parent_id=0，menu_name='系统管理'，如果ID不确定可手动调整
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status, create_by, create_time)
VALUES ('通知管理', 0, 7, 'notification', NULL, 'M', NULL, 'message', '0', 'admin', NOW());
SET @notify_menu_id = LAST_INSERT_ID();

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status, create_by, create_time)
VALUES ('站内消息', @notify_menu_id, 1, 'message', 'notification/message/index', 'C', 'notification:message:list', 'email', '0', 'admin', NOW());
SET @message_menu_id = LAST_INSERT_ID();
INSERT INTO sys_menu (menu_name, parent_id, order_num, menu_type, perms, status, create_by, create_time) VALUES
('消息查询', @message_menu_id, 1, 'F', 'notification:message:query', '0', 'admin', NOW()),
('标记已读', @message_menu_id, 2, 'F', 'notification:message:read', '0', 'admin', NOW()),
('删除消息', @message_menu_id, 3, 'F', 'notification:message:remove', '0', 'admin', NOW());

INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status, create_by, create_time)
VALUES ('预警配置', @notify_menu_id, 2, 'alert', 'notification/alert/index', 'C', 'notification:alert:list', 'alarm-warning', '0', 'admin', NOW());


-- ============================================================
-- 示例数据
-- ============================================================

-- 供应商示例数据
INSERT INTO base_supplier (supplier_code, supplier_name, supplier_type, contact_person, contact_phone, contact_email, address, credit_level, status, create_by, create_time) VALUES
('SUP-0001', '上海精密机械有限公司', '1', '张三', '13800138001', 'zhangsan@jm.com', '上海市浦东新区XX路100号', 'A', '0', 'admin', NOW()),
('SUP-0002', '广东电气配件厂', '2', '李四', '13800138002', 'lisi@gddq.com', '广东省广州市天河区XX路200号', 'B', '0', 'admin', NOW()),
('SUP-0003', '北京智维科技服务公司', '3', '王五', '13800138003', 'wangwu@zwkj.com', '北京市朝阳区XX路300号', 'A', '0', 'admin', NOW());

-- 位置示例数据（树形结构）
INSERT INTO base_location (location_code, location_name, location_type, parent_id, sort_order, status, create_by, create_time) VALUES
('LOC-A01', '一号厂区', '1', 0, 1, '0', 'admin', NOW());
SET @factory1_id = LAST_INSERT_ID();

INSERT INTO base_location (location_code, location_name, location_type, parent_id, sort_order, status, create_by, create_time) VALUES
('LOC-A01-W01', '一车间', '2', @factory1_id, 1, '0', 'admin', NOW()),
('LOC-A01-W02', '二车间', '2', @factory1_id, 2, '0', 'admin', NOW());
SET @workshop1_id = @factory1_id + 1;

INSERT INTO base_location (location_code, location_name, location_type, parent_id, sort_order, status, create_by, create_time) VALUES
('LOC-A01-W01-L01', '一号产线', '3', @workshop1_id, 1, '0', 'admin', NOW()),
('LOC-A01-W01-L02', '二号产线', '3', @workshop1_id, 2, '0', 'admin', NOW());

INSERT INTO base_location (location_code, location_name, location_type, parent_id, sort_order, status, create_by, create_time) VALUES
('LOC-WH01', '主仓库', '5', 0, 10, '0', 'admin', NOW());

-- 备件示例数据
INSERT INTO base_spare_part (part_code, part_name, part_category, model, unit, unit_price, stock_quantity, min_stock, max_stock, status, create_by, create_time) VALUES
('SP-0001', '三相异步电机', '2', 'Y132M-4 7.5kW', '台', 2800.00, 5, 2, 20, '0', 'admin', NOW()),
('SP-0002', '液压油滤芯', '3', 'HF-6550', '个', 85.00, 50, 20, 200, '0', 'admin', NOW()),
('SP-0003', '温度传感器', '4', 'PT100', '个', 120.00, 30, 10, 100, '0', 'admin', NOW()),
('SP-0004', '46号抗磨液压油', '5', 'L-HM46', '桶', 450.00, 8, 3, 30, '0', 'admin', NOW()),
('SP-0005', '骨架油封', '6', 'TC25×42×7', '个', 5.50, 100, 30, 500, '0', 'admin', NOW());

-- 维修知识库示例数据
INSERT INTO maintain_knowledge (title, fault_type, asset_category, fault_symptom, fault_cause, solution, prevention, difficulty, status, create_by, create_time) VALUES
('电机异常振动排查方案', '1', 'machine', '电机运行时振动明显增大，伴有异常噪音', '1.轴承磨损; 2.转子不平衡; 3.联轴器对中不良; 4.基础松动',
 '1.检查轴承是否磨损，必要时更换;\n2.检查转子动平衡，校正不平衡量;\n3.重新对中联轴器;\n4.紧固地脚螺栓',
 '定期润滑轴承，按周期做动平衡检测', '2', '0', 'admin', NOW()),
('液压系统压力不足处理方法', '3', 'machine', '液压系统工作压力低于设定值，执行机构动作缓慢', '1.液压泵磨损; 2.溢流阀设定不当; 3.油路泄漏; 4.液压油变质',
 '1.检查液压泵出口压力，磨损严重则更换;\n2.重新调整溢流阀压力设定;\n3.检查各接头和管路，排除泄漏;\n4.检测液压油品质，必要时更换',
 '定期检测液压油清洁度和粘度，按周期更换滤芯', '3', '0', 'admin', NOW());
