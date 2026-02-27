-- ============================================
-- EAM系统 Phase 3：点检管理模块
-- ============================================
-- 本脚本创建点检相关的6张表：
-- 1. inspect_standard   点检标准（模板）
-- 2. inspect_item       点检项目（检查项）
-- 3. inspect_plan       点检计划
-- 4. inspect_task       点检任务
-- 5. inspect_record     点检记录
-- 6. inspect_record_item 点检记录明细
-- ============================================

-- -----------------------------------------
-- 1. 点检标准表（模板）
-- 作用：定义针对某类设备的点检模板
-- 例如："数控机床日常点检标准"包含检查温度、噪音、外观等
-- -----------------------------------------
DROP TABLE IF EXISTS inspect_standard;
CREATE TABLE inspect_standard (
    standard_id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '标准ID',
    standard_code   VARCHAR(50)  NOT NULL                COMMENT '标准编码（如：STD-CNC-001）',
    standard_name   VARCHAR(200) NOT NULL                COMMENT '标准名称',
    asset_category  VARCHAR(20)  DEFAULT NULL            COMMENT '适用资产类别（关联字典 asset_category）',
    inspect_type    VARCHAR(20)  DEFAULT '1'             COMMENT '点检类型（1日常 2月度 3年度 4专项）',
    description     VARCHAR(500) DEFAULT NULL            COMMENT '标准描述',
    estimated_time  INT          DEFAULT NULL            COMMENT '预估耗时（分钟）',
    photo_required  CHAR(1)      DEFAULT '0'             COMMENT '是否需要拍照（0否 1是）',
    status          CHAR(1)      DEFAULT '0'             COMMENT '状态（0正常 1停用）',
    create_by       VARCHAR(64)  DEFAULT NULL            COMMENT '创建者',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       VARCHAR(64)  DEFAULT NULL            COMMENT '更新者',
    update_time     DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark          VARCHAR(500) DEFAULT NULL            COMMENT '备注',
    del_flag        CHAR(1)      DEFAULT '0'             COMMENT '删除标志（0正常 1删除）',
    PRIMARY KEY (standard_id),
    UNIQUE KEY uk_standard_code (standard_code)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='点检标准表';

-- -----------------------------------------
-- 2. 点检项目表（检查项）
-- 作用：标准下的具体检查条目
-- 例如：温度检测项：标准值60℃，上限80℃，下限40℃
-- -----------------------------------------
DROP TABLE IF EXISTS inspect_item;
CREATE TABLE inspect_item (
    item_id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '项目ID',
    standard_id     BIGINT       NOT NULL                COMMENT '所属标准ID',
    item_name       VARCHAR(200) NOT NULL                COMMENT '检查项名称（如：主轴温度）',
    item_type       VARCHAR(20)  DEFAULT '1'             COMMENT '项目类型（1数值型 2选择型 3文本型）',
    unit            VARCHAR(20)  DEFAULT NULL            COMMENT '单位（℃、mm、rpm等）',
    standard_value  VARCHAR(50)  DEFAULT NULL            COMMENT '标准值',
    upper_limit     VARCHAR(50)  DEFAULT NULL            COMMENT '上限值',
    lower_limit     VARCHAR(50)  DEFAULT NULL            COMMENT '下限值',
    inspect_method  VARCHAR(200) DEFAULT NULL            COMMENT '检查方法（目视、仪器测量、手感等）',
    sort_order      INT          DEFAULT 0               COMMENT '排序号',
    required        CHAR(1)      DEFAULT '1'             COMMENT '是否必填（0否 1是）',
    options         VARCHAR(500) DEFAULT NULL            COMMENT '选择型的选项（JSON，如：["正常","异常","磨损"]）',
    create_by       VARCHAR(64)  DEFAULT NULL            COMMENT '创建者',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       VARCHAR(64)  DEFAULT NULL            COMMENT '更新者',
    update_time     DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag        CHAR(1)      DEFAULT '0'             COMMENT '删除标志（0正常 1删除）',
    PRIMARY KEY (item_id),
    KEY idx_standard_id (standard_id)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='点检项目表';

-- -----------------------------------------
-- 3. 点检计划表
-- 作用：配置点检的周期和执行规则
-- 例如：数控机床每天8:00由张三执行日常点检
-- -----------------------------------------
DROP TABLE IF EXISTS inspect_plan;
CREATE TABLE inspect_plan (
    plan_id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '计划ID',
    plan_code       VARCHAR(50)  NOT NULL                COMMENT '计划编码',
    plan_name       VARCHAR(200) NOT NULL                COMMENT '计划名称',
    standard_id     BIGINT       NOT NULL                COMMENT '关联的点检标准ID',
    asset_id        BIGINT       DEFAULT NULL            COMMENT '指定资产ID（为空则对资产类别下所有资产执行）',
    cycle_type      VARCHAR(20)  NOT NULL                COMMENT '周期类型（daily每日 weekly每周 monthly每月 quarterly每季 yearly每年）',
    cycle_value     INT          DEFAULT 1               COMMENT '周期值（每N天/周/月）',
    execute_time    VARCHAR(10)  DEFAULT NULL            COMMENT '执行时间（如：08:00）',
    execute_day     VARCHAR(50)  DEFAULT NULL            COMMENT '执行日（周几/每月几号，JSON格式）',
    assign_user_id  BIGINT       DEFAULT NULL            COMMENT '指派执行人ID（员工ID）',
    assign_dept_id  BIGINT       DEFAULT NULL            COMMENT '指派部门ID',
    start_date      DATE         DEFAULT NULL            COMMENT '计划开始日期',
    end_date        DATE         DEFAULT NULL            COMMENT '计划结束日期',
    status          CHAR(1)      DEFAULT '0'             COMMENT '状态（0正常 1停用）',
    last_execute_time DATETIME   DEFAULT NULL            COMMENT '上次执行时间',
    next_execute_time DATETIME   DEFAULT NULL            COMMENT '下次执行时间',
    create_by       VARCHAR(64)  DEFAULT NULL            COMMENT '创建者',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       VARCHAR(64)  DEFAULT NULL            COMMENT '更新者',
    update_time     DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark          VARCHAR(500) DEFAULT NULL            COMMENT '备注',
    del_flag        CHAR(1)      DEFAULT '0'             COMMENT '删除标志（0正常 1删除）',
    PRIMARY KEY (plan_id),
    UNIQUE KEY uk_plan_code (plan_code),
    KEY idx_standard_id (standard_id),
    KEY idx_asset_id (asset_id)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='点检计划表';

-- -----------------------------------------
-- 4. 点检任务表
-- 作用：由点检计划自动生成或手动创建的具体任务
-- -----------------------------------------
DROP TABLE IF EXISTS inspect_task;
CREATE TABLE inspect_task (
    task_id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    task_code       VARCHAR(50)  NOT NULL                COMMENT '任务编码',
    task_name       VARCHAR(200) NOT NULL                COMMENT '任务名称',
    plan_id         BIGINT       DEFAULT NULL            COMMENT '来源计划ID（手动创建则为空）',
    standard_id     BIGINT       NOT NULL                COMMENT '点检标准ID',
    asset_id        BIGINT       NOT NULL                COMMENT '资产ID',
    asset_code      VARCHAR(50)  DEFAULT NULL            COMMENT '资产编码（冗余）',
    asset_name      VARCHAR(200) DEFAULT NULL            COMMENT '资产名称（冗余）',
    assign_user_id  BIGINT       DEFAULT NULL            COMMENT '指派执行人ID',
    assign_user_name VARCHAR(50) DEFAULT NULL            COMMENT '执行人姓名（冗余）',
    plan_start_time DATETIME     DEFAULT NULL            COMMENT '计划开始时间',
    plan_end_time   DATETIME     DEFAULT NULL            COMMENT '计划截止时间',
    actual_start_time DATETIME   DEFAULT NULL            COMMENT '实际开始时间',
    actual_end_time DATETIME     DEFAULT NULL            COMMENT '实际完成时间',
    status          CHAR(1)      DEFAULT '0'             COMMENT '任务状态（0待执行 1执行中 2已完成 3已超期 4已取消）',
    task_type       CHAR(1)      DEFAULT '0'             COMMENT '任务类型（0计划任务 1临时任务）',
    result          CHAR(1)      DEFAULT NULL            COMMENT '点检结果（0正常 1异常）',
    create_by       VARCHAR(64)  DEFAULT NULL            COMMENT '创建者',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       VARCHAR(64)  DEFAULT NULL            COMMENT '更新者',
    update_time     DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark          VARCHAR(500) DEFAULT NULL            COMMENT '备注',
    del_flag        CHAR(1)      DEFAULT '0'             COMMENT '删除标志（0正常 1删除）',
    PRIMARY KEY (task_id),
    UNIQUE KEY uk_task_code (task_code),
    KEY idx_plan_id (plan_id),
    KEY idx_asset_id (asset_id),
    KEY idx_assign_user (assign_user_id),
    KEY idx_status (status)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='点检任务表';

-- -----------------------------------------
-- 5. 点检记录表（与任务一一对应）
-- 作用：记录点检任务的执行结果
-- -----------------------------------------
DROP TABLE IF EXISTS inspect_record;
CREATE TABLE inspect_record (
    record_id       BIGINT       NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    task_id         BIGINT       NOT NULL                COMMENT '任务ID',
    asset_id        BIGINT       NOT NULL                COMMENT '资产ID',
    asset_code      VARCHAR(50)  DEFAULT NULL            COMMENT '资产编码（冗余）',
    inspector_id    BIGINT       DEFAULT NULL            COMMENT '点检人ID',
    inspector_name  VARCHAR(50)  DEFAULT NULL            COMMENT '点检人姓名（冗余）',
    inspect_time    DATETIME     DEFAULT NULL            COMMENT '点检时间',
    result          CHAR(1)      DEFAULT '0'             COMMENT '综合结果（0正常 1一般异常 2严重异常）',
    abnormal_count  INT          DEFAULT 0               COMMENT '异常项数量',
    total_count     INT          DEFAULT 0               COMMENT '总检查项数量',
    photo_urls      VARCHAR(1000) DEFAULT NULL           COMMENT '点检照片URL（JSON数组）',
    summary         VARCHAR(500) DEFAULT NULL            COMMENT '点检总结',
    status          CHAR(1)      DEFAULT '0'             COMMENT '状态（0待审核 1已审核 2已驳回）',
    review_user_id  BIGINT       DEFAULT NULL            COMMENT '审核人ID',
    review_time     DATETIME     DEFAULT NULL            COMMENT '审核时间',
    review_remark   VARCHAR(500) DEFAULT NULL            COMMENT '审核意见',
    create_by       VARCHAR(64)  DEFAULT NULL            COMMENT '创建者',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       VARCHAR(64)  DEFAULT NULL            COMMENT '更新者',
    update_time     DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag        CHAR(1)      DEFAULT '0'             COMMENT '删除标志（0正常 1删除）',
    PRIMARY KEY (record_id),
    KEY idx_task_id (task_id),
    KEY idx_asset_id (asset_id),
    KEY idx_inspector (inspector_id)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='点检记录表';

-- -----------------------------------------
-- 6. 点检记录明细表
-- 作用：每个检查项的具体测量/检查结果
-- -----------------------------------------
DROP TABLE IF EXISTS inspect_record_item;
CREATE TABLE inspect_record_item (
    record_item_id  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    record_id       BIGINT       NOT NULL                COMMENT '记录ID',
    item_id         BIGINT       NOT NULL                COMMENT '点检项目ID',
    item_name       VARCHAR(200) DEFAULT NULL            COMMENT '检查项名称（冗余）',
    standard_value  VARCHAR(50)  DEFAULT NULL            COMMENT '标准值（冗余）',
    actual_value    VARCHAR(200) DEFAULT NULL            COMMENT '实际值/实际结果',
    is_normal       CHAR(1)      DEFAULT '0'             COMMENT '是否正常（0正常 1异常）',
    abnormal_level  CHAR(1)      DEFAULT NULL            COMMENT '异常等级（1一般 2严重）',
    abnormal_desc   VARCHAR(500) DEFAULT NULL            COMMENT '异常描述',
    photo_url       VARCHAR(500) DEFAULT NULL            COMMENT '该项拍照URL',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (record_item_id),
    KEY idx_record_id (record_id),
    KEY idx_item_id (item_id)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='点检记录明细表';


-- ============================================
-- 菜单和权限数据
-- ============================================

-- 点检管理一级菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status) VALUES
('点检管理', 0, 3, 'inspect', NULL, 'M', NULL, 'inspect', '0');

-- 获取点检管理菜单的ID（假设为自增后的值）
SET @inspect_menu_id = LAST_INSERT_ID();

-- 二级菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status) VALUES
('点检标准', @inspect_menu_id, 1, 'standard', 'inspect/standard/index', 'C', 'inspect:standard:list', 'standard', '0'),
('点检计划', @inspect_menu_id, 2, 'plan', 'inspect/plan/index', 'C', 'inspect:plan:list', 'plan', '0'),
('点检任务', @inspect_menu_id, 3, 'task', 'inspect/task/index', 'C', 'inspect:task:list', 'task', '0'),
('点检记录', @inspect_menu_id, 4, 'record', 'inspect/record/index', 'C', 'inspect:record:list', 'record', '0');

-- 获取各二级菜单ID
SET @standard_menu_id = LAST_INSERT_ID();
SET @plan_menu_id = @standard_menu_id + 1;
SET @task_menu_id = @standard_menu_id + 2;
SET @record_menu_id = @standard_menu_id + 3;

-- 点检标准权限按钮
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status) VALUES
('标准查询', @standard_menu_id, 1, '', NULL, 'F', 'inspect:standard:query', NULL, '0'),
('标准新增', @standard_menu_id, 2, '', NULL, 'F', 'inspect:standard:add', NULL, '0'),
('标准修改', @standard_menu_id, 3, '', NULL, 'F', 'inspect:standard:edit', NULL, '0'),
('标准删除', @standard_menu_id, 4, '', NULL, 'F', 'inspect:standard:remove', NULL, '0');

-- 点检计划权限按钮
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status) VALUES
('计划查询', @plan_menu_id, 1, '', NULL, 'F', 'inspect:plan:query', NULL, '0'),
('计划新增', @plan_menu_id, 2, '', NULL, 'F', 'inspect:plan:add', NULL, '0'),
('计划修改', @plan_menu_id, 3, '', NULL, 'F', 'inspect:plan:edit', NULL, '0'),
('计划删除', @plan_menu_id, 4, '', NULL, 'F', 'inspect:plan:remove', NULL, '0');

-- 点检任务权限按钮
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status) VALUES
('任务查询', @task_menu_id, 1, '', NULL, 'F', 'inspect:task:query', NULL, '0'),
('任务新增', @task_menu_id, 2, '', NULL, 'F', 'inspect:task:add', NULL, '0'),
('任务修改', @task_menu_id, 3, '', NULL, 'F', 'inspect:task:edit', NULL, '0'),
('任务执行', @task_menu_id, 4, '', NULL, 'F', 'inspect:task:execute', NULL, '0'),
('任务取消', @task_menu_id, 5, '', NULL, 'F', 'inspect:task:cancel', NULL, '0');

-- 点检记录权限按钮
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status) VALUES
('记录查询', @record_menu_id, 1, '', NULL, 'F', 'inspect:record:query', NULL, '0'),
('记录审核', @record_menu_id, 2, '', NULL, 'F', 'inspect:record:review', NULL, '0');


-- ============================================
-- 字典数据补充
-- ============================================

-- 点检类型字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by) VALUES
('点检类型', 'inspect_type', '0', 'admin');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by) VALUES
(1, '日常点检', '1', 'inspect_type', '0', 'admin'),
(2, '月度点检', '2', 'inspect_type', '0', 'admin'),
(3, '年度点检', '3', 'inspect_type', '0', 'admin'),
(4, '专项点检', '4', 'inspect_type', '0', 'admin');

-- 点检项目类型字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by) VALUES
('点检项目类型', 'inspect_item_type', '0', 'admin');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by) VALUES
(1, '数值型', '1', 'inspect_item_type', '0', 'admin'),
(2, '选择型', '2', 'inspect_item_type', '0', 'admin'),
(3, '文本型', '3', 'inspect_item_type', '0', 'admin');

-- 点检周期类型字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by) VALUES
('点检周期', 'inspect_cycle', '0', 'admin');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by) VALUES
(1, '每日', 'daily', 'inspect_cycle', '0', 'admin'),
(2, '每周', 'weekly', 'inspect_cycle', '0', 'admin'),
(3, '每月', 'monthly', 'inspect_cycle', '0', 'admin'),
(4, '每季度', 'quarterly', 'inspect_cycle', '0', 'admin'),
(5, '每年', 'yearly', 'inspect_cycle', '0', 'admin');

-- 点检任务状态字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by) VALUES
('点检任务状态', 'inspect_task_status', '0', 'admin');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by) VALUES
(1, '待执行', '0', 'inspect_task_status', '0', 'admin'),
(2, '执行中', '1', 'inspect_task_status', '0', 'admin'),
(3, '已完成', '2', 'inspect_task_status', '0', 'admin'),
(4, '已超期', '3', 'inspect_task_status', '0', 'admin'),
(5, '已取消', '4', 'inspect_task_status', '0', 'admin');

-- 异常等级字典
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by) VALUES
('异常等级', 'abnormal_level', '0', 'admin');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, status, create_by) VALUES
(1, '一般异常', '1', 'abnormal_level', '0', 'admin'),
(2, '严重异常', '2', 'abnormal_level', '0', 'admin');


-- ============================================
-- 示例数据
-- ============================================

-- 点检标准示例
INSERT INTO inspect_standard (standard_code, standard_name, asset_category, inspect_type, description, estimated_time, photo_required, create_by) VALUES
('STD-CNC-001', '数控机床日常点检标准', '1', '1', '适用于所有CNC数控机床的每日点检', 30, '1', 'admin'),
('STD-CNC-002', '数控机床月度点检标准', '1', '2', '数控机床月度深度检查', 120, '1', 'admin');

-- 点检项目示例（STD-CNC-001的检查项）
SET @std_cnc_001 = (SELECT standard_id FROM inspect_standard WHERE standard_code = 'STD-CNC-001');
INSERT INTO inspect_item (standard_id, item_name, item_type, unit, standard_value, upper_limit, lower_limit, inspect_method, sort_order, required, create_by) VALUES
(@std_cnc_001, '主轴温度', '1', '℃', '55', '70', '20', '红外测温仪测量', 1, '1', 'admin'),
(@std_cnc_001, '主轴振动', '1', 'mm/s', '2.5', '4.5', '0', '振动检测仪测量', 2, '1', 'admin'),
(@std_cnc_001, '润滑油位', '2', NULL, NULL, NULL, NULL, '目视检查', 3, '1', 'admin'),
(@std_cnc_001, '外观检查', '2', NULL, NULL, NULL, NULL, '目视检查设备外观', 4, '1', 'admin'),
(@std_cnc_001, '异常噪音', '2', NULL, NULL, NULL, NULL, '听觉判断', 5, '0', 'admin');

-- 为选择型项目设置选项
UPDATE inspect_item SET options = '["正常","偏低","偏高","需补充"]' WHERE item_name = '润滑油位' AND standard_id = @std_cnc_001;
UPDATE inspect_item SET options = '["正常","轻微划痕","严重损坏","需维修"]' WHERE item_name = '外观检查' AND standard_id = @std_cnc_001;
UPDATE inspect_item SET options = '["无异常","轻微异响","明显异响"]' WHERE item_name = '异常噪音' AND standard_id = @std_cnc_001;
