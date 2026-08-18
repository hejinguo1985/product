-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码/设备巡检】本部门及以下数据权限-----------

-- 补齐缺失的部门编码字段
SET @col := (SELECT COUNT(1) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'asset_equip_type' AND COLUMN_NAME = 'sys_org_code');
SET @sql := IF(@col = 0, 'ALTER TABLE `asset_equip_type` ADD COLUMN `sys_org_code` varchar(64) DEFAULT NULL COMMENT ''所属部门编码'' AFTER `tenant_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(1) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'asset_fault' AND COLUMN_NAME = 'sys_org_code');
SET @sql := IF(@col = 0, 'ALTER TABLE `asset_fault` ADD COLUMN `sys_org_code` varchar(64) DEFAULT NULL COMMENT ''所属部门编码'' AFTER `tenant_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 菜单数据规则：本部门及以下（org_code 邮编前缀 RIGHT_LIKE）
INSERT INTO `sys_permission_data_rule`
(`id`,`permission_id`,`rule_name`,`rule_column`,`rule_conditions`,`rule_value`,`status`,`create_time`,`create_by`)
SELECT '2200000000000000702','2200000000000000002','本部门及以下','sysOrgCode','RIGHT_LIKE','#{sys_org_code}','1',NOW(),'admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission_data_rule` WHERE `id`='2200000000000000702');

INSERT INTO `sys_permission_data_rule`
(`id`,`permission_id`,`rule_name`,`rule_column`,`rule_conditions`,`rule_value`,`status`,`create_time`,`create_by`)
SELECT '2200000000000000703','2200000000000000003','本部门及以下','sysOrgCode','RIGHT_LIKE','#{sys_org_code}','1',NOW(),'admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission_data_rule` WHERE `id`='2200000000000000703');

INSERT INTO `sys_permission_data_rule`
(`id`,`permission_id`,`rule_name`,`rule_column`,`rule_conditions`,`rule_value`,`status`,`create_time`,`create_by`)
SELECT '2200000000000000704','2200000000000000004','本部门及以下','sysOrgCode','RIGHT_LIKE','#{sys_org_code}','1',NOW(),'admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission_data_rule` WHERE `id`='2200000000000000704');

INSERT INTO `sys_permission_data_rule`
(`id`,`permission_id`,`rule_name`,`rule_column`,`rule_conditions`,`rule_value`,`status`,`create_time`,`create_by`)
SELECT '2200000000000000705','2200000000000000005','本部门及以下','sysOrgCode','RIGHT_LIKE','#{sys_org_code}','1',NOW(),'admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission_data_rule` WHERE `id`='2200000000000000705');

INSERT INTO `sys_permission_data_rule`
(`id`,`permission_id`,`rule_name`,`rule_column`,`rule_conditions`,`rule_value`,`status`,`create_time`,`create_by`)
SELECT '2200000000000000706','2200000000000000006','本部门及以下','sysOrgCode','RIGHT_LIKE','#{sys_org_code}','1',NOW(),'admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission_data_rule` WHERE `id`='2200000000000000706');

INSERT INTO `sys_permission_data_rule`
(`id`,`permission_id`,`rule_name`,`rule_column`,`rule_conditions`,`rule_value`,`status`,`create_time`,`create_by`)
SELECT '2100000000000000702','2100000000000000002','本部门及以下','sysOrgCode','RIGHT_LIKE','#{sys_org_code}','1',NOW(),'admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission_data_rule` WHERE `id`='2100000000000000702');

INSERT INTO `sys_permission_data_rule`
(`id`,`permission_id`,`rule_name`,`rule_column`,`rule_conditions`,`rule_value`,`status`,`create_time`,`create_by`)
SELECT '2100000000000000703','2100000000000000003','本部门及以下','sysOrgCode','RIGHT_LIKE','#{sys_org_code}','1',NOW(),'admin'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission_data_rule` WHERE `id`='2100000000000000703');

-- 已授权这些菜单的角色，自动勾选对应数据规则
UPDATE `sys_role_permission` SET `data_rule_ids` = '2200000000000000702' WHERE `permission_id` = '2200000000000000002';
UPDATE `sys_role_permission` SET `data_rule_ids` = '2200000000000000703' WHERE `permission_id` = '2200000000000000003';
UPDATE `sys_role_permission` SET `data_rule_ids` = '2200000000000000704' WHERE `permission_id` = '2200000000000000004';
UPDATE `sys_role_permission` SET `data_rule_ids` = '2200000000000000705' WHERE `permission_id` = '2200000000000000005';
UPDATE `sys_role_permission` SET `data_rule_ids` = '2200000000000000706' WHERE `permission_id` = '2200000000000000006';
UPDATE `sys_role_permission` SET `data_rule_ids` = '2100000000000000702' WHERE `permission_id` = '2100000000000000002';
UPDATE `sys_role_permission` SET `data_rule_ids` = '2100000000000000703' WHERE `permission_id` = '2100000000000000003';

-- update-end---author:hejg ---date:2026-08-12 for：【一物一码/设备巡检】本部门及以下数据权限-----------
