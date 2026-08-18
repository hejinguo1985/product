-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】补充菜单按钮权限-----------

-- 有按钮子节点的菜单改为非叶子
UPDATE `sys_permission` SET `is_leaf` = 0
WHERE `id` IN (
  '2200000000000000002','2200000000000000003','2200000000000000004',
  '2200000000000000005','2200000000000000006'
);

-- ========== 客户管理 ==========
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000201','2200000000000000002','新增客户',NULL,NULL,0,NULL,NULL,
 2,'asset:customer:add','1',1.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000201');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000202','2200000000000000002','编辑客户',NULL,NULL,0,NULL,NULL,
 2,'asset:customer:edit','1',2.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000202');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000203','2200000000000000002','删除客户',NULL,NULL,0,NULL,NULL,
 2,'asset:customer:delete','1',3.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000203');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000204','2200000000000000002','联系人管理',NULL,NULL,0,NULL,NULL,
 2,'asset:customer:contact','1',4.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000204');

-- ========== 项目管理 ==========
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000211','2200000000000000003','新增项目',NULL,NULL,0,NULL,NULL,
 2,'asset:project:add','1',1.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000211');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000212','2200000000000000003','编辑项目',NULL,NULL,0,NULL,NULL,
 2,'asset:project:edit','1',2.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000212');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000213','2200000000000000003','删除项目',NULL,NULL,0,NULL,NULL,
 2,'asset:project:delete','1',3.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000213');

-- ========== 产品型号 ==========
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000221','2200000000000000004','新增型号',NULL,NULL,0,NULL,NULL,
 2,'asset:equipType:add','1',1.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000221');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000222','2200000000000000004','编辑型号',NULL,NULL,0,NULL,NULL,
 2,'asset:equipType:edit','1',2.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000222');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000223','2200000000000000004','删除型号',NULL,NULL,0,NULL,NULL,
 2,'asset:equipType:delete','1',3.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000223');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000224','2200000000000000004','参数模板',NULL,NULL,0,NULL,NULL,
 2,'asset:equipType:field','1',4.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000224');

-- ========== 设备台账 ==========
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000231','2200000000000000005','新增设备',NULL,NULL,0,NULL,NULL,
 2,'asset:equipment:add','1',1.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000231');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000232','2200000000000000005','编辑设备',NULL,NULL,0,NULL,NULL,
 2,'asset:equipment:edit','1',2.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000232');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000233','2200000000000000005','删除设备',NULL,NULL,0,NULL,NULL,
 2,'asset:equipment:delete','1',3.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000233');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000234','2200000000000000005','二维码',NULL,NULL,0,NULL,NULL,
 2,'asset:equipment:qrcode','1',4.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000234');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000235','2200000000000000005','导出设备',NULL,NULL,0,NULL,NULL,
 2,'asset:equipment:exportXls','1',5.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000235');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000236','2200000000000000005','导入设备',NULL,NULL,0,NULL,NULL,
 2,'asset:equipment:importExcel','1',6.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000236');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000237','2200000000000000005','下载导入模板',NULL,NULL,0,NULL,NULL,
 2,'asset:equipment:exportTemplate','1',7.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000237');

-- ========== 故障工单 ==========
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000241','2200000000000000006','处理工单',NULL,NULL,0,NULL,NULL,
 2,'asset:fault:handle','1',1.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000241');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000242','2200000000000000006','删除工单',NULL,NULL,0,NULL,NULL,
 2,'asset:fault:delete','1',2.00,0,NULL,1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,'1',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000242');

-- 授权给 admin 角色
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000301', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000201', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000301');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000302', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000202', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000302');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000303', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000203', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000303');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000304', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000204', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000304');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000311', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000211', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000311');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000312', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000212', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000312');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000313', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000213', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000313');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000321', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000221', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000321');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000322', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000222', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000322');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000323', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000223', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000323');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000324', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000224', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000324');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000331', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000231', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000331');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000332', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000232', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000332');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000333', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000233', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000333');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000334', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000234', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000334');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000335', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000235', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000335');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000336', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000236', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000336');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000337', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000237', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000337');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000341', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000241', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000341');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000342', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000242', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000342');

-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】补充菜单按钮权限-----------
