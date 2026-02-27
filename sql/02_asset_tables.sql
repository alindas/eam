-- =============================================================
-- EAM智维管理系统 - 第二阶段：资产管理模块数据库脚本
-- 包含：资产台账、资产调拨、资产借用、资产报废、资产折旧
-- =============================================================

USE eam_db;

-- =============================================================
-- 1. 资产信息表（asset_info）
-- 资产台账的核心表，记录每一项资产的详细信息
-- 包括：基本信息、技术参数、财务信息、位置信息
-- =============================================================
DROP TABLE IF EXISTS asset_info;
CREATE TABLE asset_info (
    asset_id          BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '资产ID（主键）',

    -- ===== 基本信息 =====
    asset_code        VARCHAR(50)   NOT NULL                 COMMENT '资产编码（唯一，如 EQ-2024-0001）',
    asset_name        VARCHAR(200)  NOT NULL                 COMMENT '资产名称',
    asset_category    VARCHAR(20)   DEFAULT NULL             COMMENT '资产类别（关联字典 asset_category：设备类/房产类/车辆类/办公类）',
    asset_status      VARCHAR(20)   DEFAULT '1'              COMMENT '资产状态（关联字典 asset_status：1在用 2闲置 3维修中 4已报废）',
    model             VARCHAR(100)  DEFAULT NULL             COMMENT '型号',
    specification     VARCHAR(200)  DEFAULT NULL             COMMENT '规格',
    brand             VARCHAR(100)  DEFAULT NULL             COMMENT '品牌',
    manufacturer      VARCHAR(200)  DEFAULT NULL             COMMENT '生产厂家',
    serial_number     VARCHAR(100)  DEFAULT NULL             COMMENT '出厂编号/序列号',
    production_date   DATE          DEFAULT NULL             COMMENT '出厂日期',
    image_url         VARCHAR(500)  DEFAULT NULL             COMMENT '资产图片URL',

    -- ===== 技术参数（可扩展字段，用JSON存储自定义参数） =====
    power             VARCHAR(50)   DEFAULT NULL             COMMENT '功率（如：5.5kW）',
    voltage           VARCHAR(50)   DEFAULT NULL             COMMENT '电压（如：380V）',
    rotation_speed    VARCHAR(50)   DEFAULT NULL             COMMENT '转速（如：1450r/min）',
    weight            VARCHAR(50)   DEFAULT NULL             COMMENT '重量（如：500kg）',
    extra_params      TEXT          DEFAULT NULL             COMMENT '扩展技术参数（JSON格式，如：{"压力":"0.8MPa","流量":"10m³/h"}）',

    -- ===== 财务信息 =====
    original_value    DECIMAL(14,2) DEFAULT 0.00             COMMENT '资产原值（购入价格）',
    current_value     DECIMAL(14,2) DEFAULT 0.00             COMMENT '当前净值（原值-累计折旧）',
    accumulated_depreciation DECIMAL(14,2) DEFAULT 0.00      COMMENT '累计折旧金额',
    depreciation_method VARCHAR(20) DEFAULT 'straight'       COMMENT '折旧方法（straight直线法 double_declining双倍余额递减法）',
    useful_life       INT           DEFAULT 10               COMMENT '预计使用年限',
    residual_rate     DECIMAL(5,2)  DEFAULT 5.00             COMMENT '预计残值率（%）',
    purchase_date     DATE          DEFAULT NULL             COMMENT '购入日期',
    start_use_date    DATE          DEFAULT NULL             COMMENT '启用日期（开始计算折旧的日期）',
    warranty_end_date DATE          DEFAULT NULL             COMMENT '质保到期日期',

    -- ===== 位置信息 =====
    dept_id           BIGINT        DEFAULT NULL             COMMENT '所属部门ID',
    location_id       BIGINT        DEFAULT NULL             COMMENT '位置ID（关联位置表，第五阶段实现）',
    location_desc     VARCHAR(200)  DEFAULT NULL             COMMENT '具体位置描述（如：A厂房-2楼-201室）',
    custodian_id      BIGINT        DEFAULT NULL             COMMENT '保管人（员工ID）',

    -- ===== 关联信息 =====
    supplier_id       BIGINT        DEFAULT NULL             COMMENT '供应商ID（第五阶段实现）',
    contract_no       VARCHAR(100)  DEFAULT NULL             COMMENT '合同编号',
    attachment_urls   TEXT          DEFAULT NULL             COMMENT '附件URL列表（JSON数组，存储图纸、说明书等）',

    -- ===== 二维码 =====
    qr_code           VARCHAR(500)  DEFAULT NULL             COMMENT '二维码图片URL',

    -- ===== 公共字段 =====
    del_flag          CHAR(1)       DEFAULT '0'              COMMENT '删除标志（0存在 1已删除）',
    create_by         VARCHAR(64)   DEFAULT NULL             COMMENT '创建者',
    create_time       DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         VARCHAR(64)   DEFAULT NULL             COMMENT '更新者',
    update_time       DATETIME      DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark            VARCHAR(500)  DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (asset_id),
    UNIQUE KEY uk_asset_code (asset_code),                    -- 资产编码唯一索引
    KEY idx_asset_category (asset_category),                  -- 按类别查询索引
    KEY idx_asset_status (asset_status),                      -- 按状态查询索引
    KEY idx_dept_id (dept_id)                                 -- 按部门查询索引
) ENGINE=InnoDB AUTO_INCREMENT=1000 COMMENT='资产信息表';

-- =============================================================
-- 2. 资产调拨记录表（asset_transfer）
-- 记录资产在部门之间的转移记录
-- 流程：申请 → 审批 → 执行（更新资产的部门和位置信息）
-- =============================================================
DROP TABLE IF EXISTS asset_transfer;
CREATE TABLE asset_transfer (
    transfer_id       BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '调拨ID（主键）',
    transfer_code     VARCHAR(50)   NOT NULL                 COMMENT '调拨单号（如：DB-2024-0001）',
    asset_id          BIGINT        NOT NULL                 COMMENT '资产ID',
    asset_code        VARCHAR(50)   DEFAULT NULL             COMMENT '资产编码（冗余字段，方便查询）',
    asset_name        VARCHAR(200)  DEFAULT NULL             COMMENT '资产名称（冗余字段）',

    -- ===== 调出信息 =====
    from_dept_id      BIGINT        DEFAULT NULL             COMMENT '调出部门ID',
    from_dept_name    VARCHAR(100)  DEFAULT NULL             COMMENT '调出部门名称（冗余）',
    from_location     VARCHAR(200)  DEFAULT NULL             COMMENT '调出位置',
    from_custodian_id BIGINT        DEFAULT NULL             COMMENT '原保管人ID',

    -- ===== 调入信息 =====
    to_dept_id        BIGINT        DEFAULT NULL             COMMENT '调入部门ID',
    to_dept_name      VARCHAR(100)  DEFAULT NULL             COMMENT '调入部门名称（冗余）',
    to_location       VARCHAR(200)  DEFAULT NULL             COMMENT '调入位置',
    to_custodian_id   BIGINT        DEFAULT NULL             COMMENT '新保管人ID',

    -- ===== 审批信息 =====
    transfer_reason   VARCHAR(500)  DEFAULT NULL             COMMENT '调拨原因',
    status            CHAR(1)       DEFAULT '0'              COMMENT '审批状态（0待审批 1已通过 2已驳回 3已执行）',
    apply_user_id     BIGINT        DEFAULT NULL             COMMENT '申请人ID',
    apply_time        DATETIME      DEFAULT NULL             COMMENT '申请时间',
    approve_user_id   BIGINT        DEFAULT NULL             COMMENT '审批人ID',
    approve_time      DATETIME      DEFAULT NULL             COMMENT '审批时间',
    approve_remark    VARCHAR(500)  DEFAULT NULL             COMMENT '审批意见',
    execute_time      DATETIME      DEFAULT NULL             COMMENT '执行时间（实际调拨完成时间）',

    -- ===== 公共字段 =====
    del_flag          CHAR(1)       DEFAULT '0'              COMMENT '删除标志（0存在 1已删除）',
    create_by         VARCHAR(64)   DEFAULT NULL             COMMENT '创建者',
    create_time       DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         VARCHAR(64)   DEFAULT NULL             COMMENT '更新者',
    update_time       DATETIME      DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark            VARCHAR(500)  DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (transfer_id),
    UNIQUE KEY uk_transfer_code (transfer_code),
    KEY idx_asset_id (asset_id)
) ENGINE=InnoDB AUTO_INCREMENT=1000 COMMENT='资产调拨记录表';

-- =============================================================
-- 3. 资产借用记录表（asset_borrow）
-- 记录资产的借用和归还
-- 流程：借出申请 → 审批 → 借出 → 归还
-- =============================================================
DROP TABLE IF EXISTS asset_borrow;
CREATE TABLE asset_borrow (
    borrow_id         BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '借用ID（主键）',
    borrow_code       VARCHAR(50)   NOT NULL                 COMMENT '借用单号（如：JY-2024-0001）',
    asset_id          BIGINT        NOT NULL                 COMMENT '资产ID',
    asset_code        VARCHAR(50)   DEFAULT NULL             COMMENT '资产编码（冗余字段）',
    asset_name        VARCHAR(200)  DEFAULT NULL             COMMENT '资产名称（冗余字段）',

    -- ===== 借用信息 =====
    borrower_id       BIGINT        DEFAULT NULL             COMMENT '借用人ID（员工ID）',
    borrower_name     VARCHAR(50)   DEFAULT NULL             COMMENT '借用人姓名（冗余）',
    borrower_dept_id  BIGINT        DEFAULT NULL             COMMENT '借用人部门ID',
    borrow_reason     VARCHAR(500)  DEFAULT NULL             COMMENT '借用原因',
    borrow_date       DATE          DEFAULT NULL             COMMENT '借出日期',
    expected_return_date DATE       DEFAULT NULL             COMMENT '预计归还日期',

    -- ===== 归还信息 =====
    actual_return_date DATE         DEFAULT NULL             COMMENT '实际归还日期',
    return_condition  VARCHAR(500)  DEFAULT NULL             COMMENT '归还时设备状况',

    -- ===== 审批信息 =====
    status            CHAR(1)       DEFAULT '0'              COMMENT '状态（0待审批 1已借出 2已归还 3已驳回 4超期未还）',
    approve_user_id   BIGINT        DEFAULT NULL             COMMENT '审批人ID',
    approve_time      DATETIME      DEFAULT NULL             COMMENT '审批时间',
    approve_remark    VARCHAR(500)  DEFAULT NULL             COMMENT '审批意见',

    -- ===== 公共字段 =====
    del_flag          CHAR(1)       DEFAULT '0'              COMMENT '删除标志（0存在 1已删除）',
    create_by         VARCHAR(64)   DEFAULT NULL             COMMENT '创建者',
    create_time       DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         VARCHAR(64)   DEFAULT NULL             COMMENT '更新者',
    update_time       DATETIME      DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark            VARCHAR(500)  DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (borrow_id),
    UNIQUE KEY uk_borrow_code (borrow_code),
    KEY idx_asset_id (asset_id),
    KEY idx_borrower_id (borrower_id)
) ENGINE=InnoDB AUTO_INCREMENT=1000 COMMENT='资产借用记录表';

-- =============================================================
-- 4. 资产报废记录表（asset_scrap）
-- 记录资产的报废申请与审批
-- 流程：报废申请 → 审批 → 执行（资产状态变更为已报废）
-- =============================================================
DROP TABLE IF EXISTS asset_scrap;
CREATE TABLE asset_scrap (
    scrap_id          BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '报废ID（主键）',
    scrap_code        VARCHAR(50)   NOT NULL                 COMMENT '报废单号（如：BF-2024-0001）',
    asset_id          BIGINT        NOT NULL                 COMMENT '资产ID',
    asset_code        VARCHAR(50)   DEFAULT NULL             COMMENT '资产编码（冗余字段）',
    asset_name        VARCHAR(200)  DEFAULT NULL             COMMENT '资产名称（冗余字段）',

    -- ===== 报废信息 =====
    scrap_reason      VARCHAR(500)  DEFAULT NULL             COMMENT '报废原因',
    scrap_type        VARCHAR(20)   DEFAULT NULL             COMMENT '报废类型（1正常报废 2损坏报废 3技术淘汰）',
    original_value    DECIMAL(14,2) DEFAULT 0.00             COMMENT '资产原值',
    current_value     DECIMAL(14,2) DEFAULT 0.00             COMMENT '报废时净值',
    scrap_value       DECIMAL(14,2) DEFAULT 0.00             COMMENT '残值回收金额',
    scrap_date        DATE          DEFAULT NULL             COMMENT '报废日期',

    -- ===== 审批信息 =====
    status            CHAR(1)       DEFAULT '0'              COMMENT '审批状态（0待审批 1已通过 2已驳回 3已执行）',
    apply_user_id     BIGINT        DEFAULT NULL             COMMENT '申请人ID',
    apply_time        DATETIME      DEFAULT NULL             COMMENT '申请时间',
    approve_user_id   BIGINT        DEFAULT NULL             COMMENT '审批人ID',
    approve_time      DATETIME      DEFAULT NULL             COMMENT '审批时间',
    approve_remark    VARCHAR(500)  DEFAULT NULL             COMMENT '审批意见',

    -- ===== 公共字段 =====
    del_flag          CHAR(1)       DEFAULT '0'              COMMENT '删除标志（0存在 1已删除）',
    create_by         VARCHAR(64)   DEFAULT NULL             COMMENT '创建者',
    create_time       DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         VARCHAR(64)   DEFAULT NULL             COMMENT '更新者',
    update_time       DATETIME      DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark            VARCHAR(500)  DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (scrap_id),
    UNIQUE KEY uk_scrap_code (scrap_code),
    KEY idx_asset_id (asset_id)
) ENGINE=InnoDB AUTO_INCREMENT=1000 COMMENT='资产报废记录表';

-- =============================================================
-- 5. 资产折旧记录表（asset_depreciation）
-- 按月记录每项资产的折旧明细
-- 由定时任务每月自动计算生成
-- =============================================================
DROP TABLE IF EXISTS asset_depreciation;
CREATE TABLE asset_depreciation (
    depreciation_id   BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '折旧记录ID（主键）',
    asset_id          BIGINT        NOT NULL                 COMMENT '资产ID',
    asset_code        VARCHAR(50)   DEFAULT NULL             COMMENT '资产编码（冗余字段）',

    -- ===== 折旧信息 =====
    depreciation_year INT           NOT NULL                 COMMENT '折旧年份（如：2024）',
    depreciation_month INT          NOT NULL                 COMMENT '折旧月份（如：1-12）',
    depreciation_method VARCHAR(20) DEFAULT NULL             COMMENT '折旧方法（straight直线法 double_declining双倍余额递减法）',
    original_value    DECIMAL(14,2) DEFAULT 0.00             COMMENT '资产原值',
    begin_value       DECIMAL(14,2) DEFAULT 0.00             COMMENT '期初净值',
    depreciation_amount DECIMAL(14,2) DEFAULT 0.00           COMMENT '本期折旧金额',
    accumulated_amount  DECIMAL(14,2) DEFAULT 0.00           COMMENT '累计折旧金额',
    end_value         DECIMAL(14,2) DEFAULT 0.00             COMMENT '期末净值',

    -- ===== 公共字段 =====
    create_by         VARCHAR(64)   DEFAULT NULL             COMMENT '创建者',
    create_time       DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (depreciation_id),
    KEY idx_asset_id (asset_id),
    UNIQUE KEY uk_asset_year_month (asset_id, depreciation_year, depreciation_month) -- 同一资产同一月份只有一条记录
) ENGINE=InnoDB AUTO_INCREMENT=1000 COMMENT='资产折旧记录表';

-- =============================================================
-- 6. 资产维修记录表（asset_repair）
-- 关联维修工单，记录资产的维修历史
-- （维修工单的完整流转在第五阶段实现，这里先记录基本的维修记录）
-- =============================================================
DROP TABLE IF EXISTS asset_repair;
CREATE TABLE asset_repair (
    repair_id         BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '维修记录ID（主键）',
    repair_code       VARCHAR(50)   NOT NULL                 COMMENT '维修单号（如：WX-2024-0001）',
    asset_id          BIGINT        NOT NULL                 COMMENT '资产ID',
    asset_code        VARCHAR(50)   DEFAULT NULL             COMMENT '资产编码（冗余字段）',
    asset_name        VARCHAR(200)  DEFAULT NULL             COMMENT '资产名称（冗余字段）',

    -- ===== 故障信息 =====
    fault_description VARCHAR(1000) DEFAULT NULL             COMMENT '故障描述',
    fault_time        DATETIME      DEFAULT NULL             COMMENT '故障发生时间',
    fault_level       VARCHAR(20)   DEFAULT NULL             COMMENT '故障等级（关联字典 repair_level：1小修 2中修 3大修）',
    report_user_id    BIGINT        DEFAULT NULL             COMMENT '报修人ID',

    -- ===== 维修信息 =====
    repair_user_id    BIGINT        DEFAULT NULL             COMMENT '维修人ID（员工ID）',
    repair_user_name  VARCHAR(50)   DEFAULT NULL             COMMENT '维修人姓名（冗余）',
    repair_start_time DATETIME      DEFAULT NULL             COMMENT '维修开始时间',
    repair_end_time   DATETIME      DEFAULT NULL             COMMENT '维修完成时间',
    repair_content    VARCHAR(1000) DEFAULT NULL             COMMENT '维修内容/处理措施',
    repair_cost       DECIMAL(14,2) DEFAULT 0.00             COMMENT '维修费用',
    spare_parts_used  VARCHAR(500)  DEFAULT NULL             COMMENT '使用的备件（JSON格式）',

    -- ===== 状态信息 =====
    status            CHAR(1)       DEFAULT '0'              COMMENT '状态（0待维修 1维修中 2已完成 3已验收）',
    accept_user_id    BIGINT        DEFAULT NULL             COMMENT '验收人ID',
    accept_time       DATETIME      DEFAULT NULL             COMMENT '验收时间',
    accept_remark     VARCHAR(500)  DEFAULT NULL             COMMENT '验收意见',

    -- ===== 公共字段 =====
    del_flag          CHAR(1)       DEFAULT '0'              COMMENT '删除标志（0存在 1已删除）',
    create_by         VARCHAR(64)   DEFAULT NULL             COMMENT '创建者',
    create_time       DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         VARCHAR(64)   DEFAULT NULL             COMMENT '更新者',
    update_time       DATETIME      DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark            VARCHAR(500)  DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (repair_id),
    UNIQUE KEY uk_repair_code (repair_code),
    KEY idx_asset_id (asset_id)
) ENGINE=InnoDB AUTO_INCREMENT=1000 COMMENT='资产维修记录表';


-- =============================================================
-- 补充菜单权限数据（资产管理模块）
-- =============================================================

-- ----- 资产管理子菜单 -----
INSERT INTO sys_menu VALUES (200, '资产台账', 2, 1, 'info',         'asset/info/index',         'C', 'asset:info:list',         'documentation', '0', '0', 'admin', NOW(), NULL, NULL, '资产台账管理');
INSERT INTO sys_menu VALUES (201, '资产调拨', 2, 2, 'transfer',     'asset/transfer/index',     'C', 'asset:transfer:list',     'swap',          '0', '0', 'admin', NOW(), NULL, NULL, '资产调拨管理');
INSERT INTO sys_menu VALUES (202, '资产借用', 2, 3, 'borrow',       'asset/borrow/index',       'C', 'asset:borrow:list',       'link',          '0', '0', 'admin', NOW(), NULL, NULL, '资产借用管理');
INSERT INTO sys_menu VALUES (203, '资产报废', 2, 4, 'scrap',        'asset/scrap/index',        'C', 'asset:scrap:list',        'delete',        '0', '0', 'admin', NOW(), NULL, NULL, '资产报废管理');
INSERT INTO sys_menu VALUES (204, '折旧管理', 2, 5, 'depreciation', 'asset/depreciation/index', 'C', 'asset:depreciation:list', 'money',         '0', '0', 'admin', NOW(), NULL, NULL, '资产折旧管理');
INSERT INTO sys_menu VALUES (205, '维修记录', 2, 6, 'repair',       'asset/repair/index',       'C', 'asset:repair:list',       'build',         '0', '0', 'admin', NOW(), NULL, NULL, '资产维修记录');

-- ----- 资产台账按钮权限 -----
INSERT INTO sys_menu VALUES (2001, '资产查询',   200, 1, NULL, NULL, 'F', 'asset:info:query',    NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2002, '资产新增',   200, 2, NULL, NULL, 'F', 'asset:info:add',      NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2003, '资产修改',   200, 3, NULL, NULL, 'F', 'asset:info:edit',     NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2004, '资产删除',   200, 4, NULL, NULL, 'F', 'asset:info:remove',   NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2005, '资产导出',   200, 5, NULL, NULL, 'F', 'asset:info:export',   NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2006, '资产导入',   200, 6, NULL, NULL, 'F', 'asset:info:import',   NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);

-- ----- 资产调拨按钮权限 -----
INSERT INTO sys_menu VALUES (2010, '调拨查询',   201, 1, NULL, NULL, 'F', 'asset:transfer:query',   NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2011, '调拨申请',   201, 2, NULL, NULL, 'F', 'asset:transfer:add',     NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2012, '调拨审批',   201, 3, NULL, NULL, 'F', 'asset:transfer:approve', NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);

-- ----- 资产借用按钮权限 -----
INSERT INTO sys_menu VALUES (2020, '借用查询',   202, 1, NULL, NULL, 'F', 'asset:borrow:query',   NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2021, '借用申请',   202, 2, NULL, NULL, 'F', 'asset:borrow:add',     NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2022, '借用审批',   202, 3, NULL, NULL, 'F', 'asset:borrow:approve', NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2023, '归还登记',   202, 4, NULL, NULL, 'F', 'asset:borrow:return',  NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);

-- ----- 资产报废按钮权限 -----
INSERT INTO sys_menu VALUES (2030, '报废查询',   203, 1, NULL, NULL, 'F', 'asset:scrap:query',   NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2031, '报废申请',   203, 2, NULL, NULL, 'F', 'asset:scrap:add',     NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2032, '报废审批',   203, 3, NULL, NULL, 'F', 'asset:scrap:approve', NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);

-- ----- 维修记录按钮权限 -----
INSERT INTO sys_menu VALUES (2050, '维修查询',   205, 1, NULL, NULL, 'F', 'asset:repair:query',   NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2051, '维修登记',   205, 2, NULL, NULL, 'F', 'asset:repair:add',     NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2052, '维修修改',   205, 3, NULL, NULL, 'F', 'asset:repair:edit',    NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_menu VALUES (2053, '维修验收',   205, 4, NULL, NULL, 'F', 'asset:repair:accept',  NULL, '0', '0', 'admin', NOW(), NULL, NULL, NULL);

-- 给管理员角色分配资产管理权限
INSERT INTO sys_role_menu VALUES (1, 200), (1, 201), (1, 202), (1, 203), (1, 204), (1, 205);
INSERT INTO sys_role_menu VALUES (1, 2001), (1, 2002), (1, 2003), (1, 2004), (1, 2005), (1, 2006);
INSERT INTO sys_role_menu VALUES (1, 2010), (1, 2011), (1, 2012);
INSERT INTO sys_role_menu VALUES (1, 2020), (1, 2021), (1, 2022), (1, 2023);
INSERT INTO sys_role_menu VALUES (1, 2030), (1, 2031), (1, 2032);
INSERT INTO sys_role_menu VALUES (1, 2050), (1, 2051), (1, 2052), (1, 2053);

-- 给资产管理员角色分配资产管理权限
INSERT INTO sys_role_menu VALUES (2, 2), (2, 200), (2, 201), (2, 202), (2, 203), (2, 204), (2, 205);
INSERT INTO sys_role_menu VALUES (2, 2001), (2, 2002), (2, 2003), (2, 2004), (2, 2005), (2, 2006);
INSERT INTO sys_role_menu VALUES (2, 2010), (2, 2011), (2, 2012);
INSERT INTO sys_role_menu VALUES (2, 2020), (2, 2021), (2, 2022), (2, 2023);
INSERT INTO sys_role_menu VALUES (2, 2030), (2, 2031), (2, 2032);
INSERT INTO sys_role_menu VALUES (2, 2050), (2, 2051), (2, 2052), (2, 2053);

-- 插入示例资产数据（方便测试）
INSERT INTO asset_info (asset_id, asset_code, asset_name, asset_category, asset_status, model, specification, brand, manufacturer, original_value, current_value, useful_life, residual_rate, purchase_date, start_use_date, warranty_end_date, dept_id, location_desc, depreciation_method, create_by, create_time) VALUES
(1, 'EQ-2024-0001', 'CNC数控车床',       '1', '1', 'CK6140', '最大加工直径400mm', '沈阳机床', '沈阳机床股份有限公司', 250000.00, 225000.00, 10, 5.00, '2024-01-15', '2024-02-01', '2027-01-15', 3, 'A厂房-1楼-车间1', 'straight', 'admin', NOW()),
(2, 'EQ-2024-0002', '立式加工中心',       '1', '1', 'VMC850', '行程850x500x500mm', '大连机床', '大连机床集团有限公司', 380000.00, 342000.00, 10, 5.00, '2024-03-10', '2024-04-01', '2027-03-10', 3, 'A厂房-1楼-车间2', 'straight', 'admin', NOW()),
(3, 'EQ-2024-0003', '空气压缩机',         '1', '1', 'GA30+',  '排气量5.0m³/min',   'Atlas Copco', '阿特拉斯·科普柯', 120000.00, 108000.00, 10, 5.00, '2024-05-20', '2024-06-01', '2026-05-20', 3, 'B厂房-1楼-动力室', 'straight', 'admin', NOW()),
(4, 'VH-2024-0001', '叉车',               '3', '1', 'CPCD30', '3吨柴油叉车',       '合力',     '安徽合力股份有限公司', 85000.00,  76500.00,  8,  5.00, '2024-02-28', '2024-03-15', '2026-02-28', 3, '仓库区',           'straight', 'admin', NOW()),
(5, 'OF-2024-0001', '办公电脑',            '4', '1', 'ThinkPad T14', 'i7/16G/512G SSD', 'Lenovo', '联想集团',           8500.00,   7650.00,   5,  5.00, '2024-06-01', '2024-06-15', '2027-06-01', 2, '办公楼-3楼-301室', 'straight', 'admin', NOW());

-- 插入报废类型字典数据
INSERT INTO sys_dict_type VALUES (8, '报废类型', 'scrap_type', '0', 'admin', NOW(), NULL, NULL, '资产报废类型');
INSERT INTO sys_dict_data VALUES (25, 1, '正常报废',   '1', 'scrap_type', NULL, 'info',    'Y', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (26, 2, '损坏报废',   '2', 'scrap_type', NULL, 'warning', 'N', '0', 'admin', NOW(), NULL, NULL, NULL);
INSERT INTO sys_dict_data VALUES (27, 3, '技术淘汰',   '3', 'scrap_type', NULL, 'danger',  'N', '0', 'admin', NOW(), NULL, NULL, NULL);

-- 插入折旧方法字典数据
INSERT INTO sys_dict_type VALUES (9, '折旧方法', 'depreciation_method', '0', 'admin', NOW(), NULL, NULL, '资产折旧方法');
INSERT INTO sys_dict_data VALUES (28, 1, '直线法',         'straight',          'depreciation_method', NULL, NULL, 'Y', '0', 'admin', NOW(), NULL, NULL, '年折旧额=（原值-残值）÷使用年限');
INSERT INTO sys_dict_data VALUES (29, 2, '双倍余额递减法', 'double_declining',  'depreciation_method', NULL, NULL, 'N', '0', 'admin', NOW(), NULL, NULL, '年折旧率=2÷使用年限×100%');
