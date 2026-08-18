-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】补充菜单按钮权限-----------

UPDATE `sys_permission` SET `is_leaf` = 0
WHERE `id` IN ('2100000000000000002', '2100000000000000003');

-- ========== 通用巡检 ==========
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000401','2100000000000000002','新增设备',NULL,NULL,0,NULL,NULL,
 2,'insp:general:add','1',1.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000401');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000402','2100000000000000002','编辑设备',NULL,NULL,0,NULL,NULL,
 2,'insp:general:edit','1',2.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000402');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000403','2100000000000000002','删除设备',NULL,NULL,0,NULL,NULL,
 2,'insp:general:delete','1',3.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000403');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000404','2100000000000000002','扫码/开始巡检',NULL,NULL,0,NULL,NULL,
 2,'insp:general:inspect','1',4.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000404');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000405','2100000000000000002','二维码',NULL,NULL,0,NULL,NULL,
 2,'insp:general:qrcode','1',5.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000405');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000406','2100000000000000002','导出巡检记录',NULL,NULL,0,NULL,NULL,
 2,'insp:general:record:exportXls','1',6.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000406');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000407','2100000000000000002','删除巡检记录',NULL,NULL,0,NULL,NULL,
 2,'insp:general:record:delete','1',7.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000407');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000408','2100000000000000002','更新异常进度',NULL,NULL,0,NULL,NULL,
 2,'insp:general:repair:edit','1',8.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000408');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000409','2100000000000000002','删除异常跟进',NULL,NULL,0,NULL,NULL,
 2,'insp:general:repair:delete','1',9.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000409');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000410','2100000000000000002','导出异常跟进',NULL,NULL,0,NULL,NULL,
 2,'insp:general:repair:exportXls','1',10.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000410');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000411','2100000000000000002','检查项配置',NULL,NULL,0,NULL,NULL,
 2,'insp:general:checkItem','1',11.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000411');

-- ========== 配电箱巡检 ==========
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000501','2100000000000000003','新增配电箱',NULL,NULL,0,NULL,NULL,
 2,'insp:pdb:add','1',1.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000501');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000502','2100000000000000003','编辑配电箱',NULL,NULL,0,NULL,NULL,
 2,'insp:pdb:edit','1',2.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000502');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000503','2100000000000000003','删除配电箱',NULL,NULL,0,NULL,NULL,
 2,'insp:pdb:delete','1',3.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000503');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000504','2100000000000000003','扫码/开始巡检',NULL,NULL,0,NULL,NULL,
 2,'insp:pdb:inspect','1',4.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000504');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000505','2100000000000000003','二维码',NULL,NULL,0,NULL,NULL,
 2,'insp:pdb:qrcode','1',5.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000505');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000506','2100000000000000003','导出巡检记录',NULL,NULL,0,NULL,NULL,
 2,'insp:pdb:record:exportXls','1',6.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000506');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000507','2100000000000000003','删除巡检记录',NULL,NULL,0,NULL,NULL,
 2,'insp:pdb:record:delete','1',7.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000507');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000508','2100000000000000003','更新异常进度',NULL,NULL,0,NULL,NULL,
 2,'insp:pdb:repair:edit','1',8.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000508');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000509','2100000000000000003','删除异常跟进',NULL,NULL,0,NULL,NULL,
 2,'insp:pdb:repair:delete','1',9.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000509');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000510','2100000000000000003','导出异常跟进',NULL,NULL,0,NULL,NULL,
 2,'insp:pdb:repair:exportXls','1',10.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000510');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000511','2100000000000000003','检查项配置',NULL,NULL,0,NULL,NULL,
 2,'insp:pdb:checkItem','1',11.00,0,NULL,1,0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000511');

-- 授权给 admin 角色
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000601', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000401', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000601');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000602', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000402', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000602');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000603', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000403', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000603');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000604', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000404', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000604');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000605', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000405', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000605');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000606', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000406', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000606');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000607', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000407', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000607');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000608', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000408', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000608');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000609', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000409', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000609');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000610', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000410', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000610');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000611', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000411', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000611');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000621', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000501', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000621');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000622', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000502', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000622');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000623', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000503', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000623');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000624', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000504', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000624');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000625', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000505', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000625');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000626', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000506', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000626');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000627', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000507', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000627');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000628', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000508', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000628');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000629', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000509', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000629');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000630', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000510', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000630');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000631', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000511', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000631');

-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】补充菜单按钮权限-----------
