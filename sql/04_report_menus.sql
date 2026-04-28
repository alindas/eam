-- ============================================
-- EAM系统 Phase 4：报表分析菜单权限
-- ============================================

-- 报表分析一级菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status) VALUES
('报表分析', 0, 4, 'report', NULL, 'M', NULL, 'chart', '0');

SET @report_menu_id = LAST_INSERT_ID();

-- 二级菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, perms, icon, status) VALUES
('资产报表', @report_menu_id, 1, 'asset', 'report/asset/index', 'C', 'report:asset:view', 'asset-report', '0'),
('点检报表', @report_menu_id, 2, 'inspect', 'report/inspect/index', 'C', 'report:inspect:view', 'inspect-report', '0'),
('设备健康', @report_menu_id, 3, 'health', 'report/health/index', 'C', 'report:asset:view', 'health', '0');
