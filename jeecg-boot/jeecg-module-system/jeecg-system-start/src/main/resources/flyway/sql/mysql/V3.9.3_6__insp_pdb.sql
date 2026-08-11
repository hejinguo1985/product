-- update-begin---author:hejg ---date:2026-08-11 for：【设备巡检】配电箱巡检菜单（不再写入通用巡检表）-----------
-- 说明：配电箱业务表由 V3.9.3_9 独立创建；本脚本仅注册菜单，禁止再向 insp_equipment / insp_equip_type 写入。

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2100000000000000003','2100000000000000001','配电箱巡检','/insp/pdb','insp/pdb/index',1,NULL,NULL,
 1,NULL,'0',2.00,0,'ant-design:box-plot-outlined',1,
 0,0,0,'一箱一码，扫码巡检配电箱','admin',NOW(),NULL,NULL,0,0,NULL,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2100000000000000003');

INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2100000000000000103', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000003', NULL, NOW(), '127.0.0.1'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2100000000000000103');
-- update-end---author:hejg ---date:2026-08-11 for：【设备巡检】配电箱巡检菜单（不再写入通用巡检表）-----------
