-- update-begin---author:hejg ---date:2026-08-12 for：【一物一码】独立表与菜单-----------

CREATE TABLE IF NOT EXISTS `asset_customer` (
  `id` varchar(36) NOT NULL,
  `customer_code` varchar(64) DEFAULT NULL COMMENT '客户编码',
  `customer_name` varchar(128) NOT NULL COMMENT '客户名称',
  `contact_phone` varchar(32) DEFAULT NULL COMMENT '主联系电话',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `remark` varchar(500) DEFAULT NULL,
  `status` varchar(16) DEFAULT '启用' COMMENT '启用/停用',
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `sys_org_code` varchar(64) DEFAULT NULL,
  `del_flag` int DEFAULT 0,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_asset_customer_code` (`customer_code`),
  KEY `idx_asset_customer_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='一物一码-客户';

CREATE TABLE IF NOT EXISTS `asset_customer_contact` (
  `id` varchar(36) NOT NULL,
  `customer_id` varchar(36) NOT NULL COMMENT '客户ID',
  `contact_name` varchar(64) NOT NULL COMMENT '联系人姓名',
  `mobile` varchar(32) DEFAULT NULL COMMENT '手机号',
  `email` varchar(128) DEFAULT NULL,
  `title` varchar(64) DEFAULT NULL COMMENT '职务',
  `username` varchar(64) DEFAULT NULL COMMENT '绑定系统登录账号',
  `is_primary` int DEFAULT 0 COMMENT '是否主联系人 1是',
  `remark` varchar(255) DEFAULT NULL,
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `del_flag` int DEFAULT 0,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_asset_contact_customer` (`customer_id`),
  KEY `idx_asset_contact_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='一物一码-客户联系人';

CREATE TABLE IF NOT EXISTS `asset_project` (
  `id` varchar(36) NOT NULL,
  `customer_id` varchar(36) DEFAULT NULL COMMENT '所属客户',
  `project_code` varchar(64) DEFAULT NULL,
  `project_name` varchar(128) NOT NULL,
  `site_address` varchar(255) DEFAULT NULL COMMENT '项目/工地地址',
  `remark` varchar(500) DEFAULT NULL,
  `status` varchar(16) DEFAULT '进行中',
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `sys_org_code` varchar(64) DEFAULT NULL,
  `del_flag` int DEFAULT 0,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_asset_project_customer` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='一物一码-项目';

CREATE TABLE IF NOT EXISTS `asset_equip_type` (
  `id` varchar(36) NOT NULL,
  `type_code` varchar(64) DEFAULT NULL,
  `type_name` varchar(128) NOT NULL COMMENT '产品型号/类型名称',
  `remark` varchar(500) DEFAULT NULL,
  `sort_no` int DEFAULT 0,
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `del_flag` int DEFAULT 0,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='一物一码-产品型号';

CREATE TABLE IF NOT EXISTS `asset_equip_field` (
  `id` varchar(36) NOT NULL,
  `type_id` varchar(36) NOT NULL COMMENT '型号ID',
  `field_code` varchar(64) NOT NULL COMMENT '字段编码',
  `field_name` varchar(128) NOT NULL COMMENT '字段名称',
  `field_type` varchar(32) DEFAULT 'text' COMMENT 'text/number/date/select/textarea',
  `options` varchar(500) DEFAULT NULL COMMENT '下拉选项逗号分隔',
  `required` int DEFAULT 0,
  `scan_show` int DEFAULT 1 COMMENT '扫码是否展示',
  `customer_show` int DEFAULT 1 COMMENT '客户是否可见',
  `sort_no` int DEFAULT 0,
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `del_flag` int DEFAULT 0,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_asset_field_type` (`type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='一物一码-型号参数定义';

CREATE TABLE IF NOT EXISTS `asset_equipment` (
  `id` varchar(36) NOT NULL,
  `equip_code` varchar(64) NOT NULL COMMENT '设备编码/一物一码',
  `equip_name` varchar(128) NOT NULL,
  `type_id` varchar(36) DEFAULT NULL,
  `type_name` varchar(128) DEFAULT NULL,
  `customer_id` varchar(36) DEFAULT NULL,
  `customer_name` varchar(128) DEFAULT NULL,
  `project_id` varchar(36) DEFAULT NULL,
  `project_name` varchar(128) DEFAULT NULL,
  `serial_no` varchar(64) DEFAULT NULL COMMENT '出厂序列号',
  `model_spec` varchar(128) DEFAULT NULL COMMENT '规格型号',
  `location` varchar(255) DEFAULT NULL COMMENT '安装位置',
  `responsible` varchar(64) DEFAULT NULL COMMENT '厂内责任人',
  `status` varchar(16) DEFAULT '正常' COMMENT '正常/异常/停用',
  `params_json` text COMMENT '动态参数JSON',
  `images` text COMMENT '设备图片多张逗号分隔',
  `drawings` text COMMENT '图纸资料多个逗号分隔',
  `customer_can_view_drawing` int DEFAULT 0 COMMENT '客户是否可看图纸',
  `remark` varchar(500) DEFAULT NULL,
  `last_service_time` datetime DEFAULT NULL,
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `sys_org_code` varchar(64) DEFAULT NULL,
  `del_flag` int DEFAULT 0,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_asset_equip_code_tenant` (`equip_code`,`tenant_id`,`del_flag`),
  KEY `idx_asset_equip_customer` (`customer_id`),
  KEY `idx_asset_equip_project` (`project_id`),
  KEY `idx_asset_equip_type` (`type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='一物一码-设备台账';

CREATE TABLE IF NOT EXISTS `asset_fault` (
  `id` varchar(36) NOT NULL,
  `equip_id` varchar(36) NOT NULL,
  `equip_code` varchar(64) DEFAULT NULL,
  `equip_name` varchar(128) DEFAULT NULL,
  `customer_id` varchar(36) DEFAULT NULL,
  `fault_type` varchar(64) DEFAULT NULL,
  `description` varchar(1000) DEFAULT NULL,
  `photos` text,
  `status` varchar(16) DEFAULT '待处理' COMMENT '待处理/处理中/已完成',
  `reporter` varchar(64) DEFAULT NULL,
  `reporter_username` varchar(64) DEFAULT NULL,
  `report_time` datetime DEFAULT NULL,
  `handler` varchar(64) DEFAULT NULL,
  `handle_remark` varchar(1000) DEFAULT NULL,
  `handle_photos` text,
  `finish_time` datetime DEFAULT NULL,
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `del_flag` int DEFAULT 0,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_asset_fault_equip` (`equip_id`),
  KEY `idx_asset_fault_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='一物一码-故障申报';

CREATE TABLE IF NOT EXISTS `asset_service_record` (
  `id` varchar(36) NOT NULL,
  `equip_id` varchar(36) NOT NULL,
  `equip_code` varchar(64) DEFAULT NULL,
  `equip_name` varchar(128) DEFAULT NULL,
  `service_type` varchar(32) DEFAULT '现场检查' COMMENT '现场检查/维修保养',
  `result` varchar(16) DEFAULT '正常' COMMENT '正常/异常',
  `description` varchar(1000) DEFAULT NULL,
  `photos` text,
  `engineer` varchar(64) DEFAULT NULL,
  `engineer_username` varchar(64) DEFAULT NULL,
  `service_time` datetime DEFAULT NULL,
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `del_flag` int DEFAULT 0,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_asset_service_equip` (`equip_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='一物一码-现场服务记录';

-- 示例型号与字段
INSERT INTO `asset_equip_type` (`id`,`type_code`,`type_name`,`remark`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000001001','MOTOR','三相异步电机','出厂电机示例型号',1,'admin',NOW(),0,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_type` WHERE `id`='2200000000000001001');

INSERT INTO `asset_equip_field` (`id`,`type_id`,`field_code`,`field_name`,`field_type`,`required`,`scan_show`,`customer_show`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000001101','2200000000000001001','rated_power','额定功率(kW)','text',1,1,1,1,'admin',NOW(),0,0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_field` WHERE `id`='2200000000000001101');
INSERT INTO `asset_equip_field` (`id`,`type_id`,`field_code`,`field_name`,`field_type`,`required`,`scan_show`,`customer_show`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000001102','2200000000000001001','rated_voltage','额定电压(V)','text',1,1,1,2,'admin',NOW(),0,0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_field` WHERE `id`='2200000000000001102');
INSERT INTO `asset_equip_field` (`id`,`type_id`,`field_code`,`field_name`,`field_type`,`required`,`scan_show`,`customer_show`,`sort_no`,`create_by`,`create_time`,`del_flag`,`tenant_id`)
SELECT '2200000000000001103','2200000000000001001','manufacture_date','出厂日期','date',0,1,1,3,'admin',NOW(),0,0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `asset_equip_field` WHERE `id`='2200000000000001103');

-- 菜单：一物一码
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000001',NULL,'一物一码','/asset','layouts/default/index',1,NULL,'/asset/equipment',
 0,NULL,'0',3.50,0,'ant-design:qrcode-outlined',0,
 0,0,0,'出厂一物一码与售后服务','admin',NOW(),NULL,NULL,0,0,NULL,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000001');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000002','2200000000000000001','客户管理','/asset/customer','asset/customer/index',1,NULL,NULL,
 1,NULL,'0',1.00,0,'ant-design:team-outlined',1,
 0,0,0,'客户与联系人','admin',NOW(),NULL,NULL,0,0,NULL,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000002');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000003','2200000000000000001','项目管理','/asset/project','asset/project/index',1,NULL,NULL,
 1,NULL,'0',2.00,0,'ant-design:project-outlined',1,
 0,0,0,'客户项目/工地','admin',NOW(),NULL,NULL,0,0,NULL,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000003');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000004','2200000000000000001','产品型号','/asset/equipType','asset/equipType/index',1,NULL,NULL,
 1,NULL,'0',3.00,0,'ant-design:appstore-outlined',1,
 0,0,0,'型号与参数模板','admin',NOW(),NULL,NULL,0,0,NULL,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000004');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000005','2200000000000000001','设备台账','/asset/equipment','asset/equipment/index',1,NULL,NULL,
 1,NULL,'0',4.00,0,'ant-design:database-outlined',1,
 0,0,0,'出厂设备一物一码','admin',NOW(),NULL,NULL,0,0,NULL,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000005');

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
SELECT '2200000000000000006','2200000000000000001','故障工单','/asset/fault','asset/fault/index',1,NULL,NULL,
 1,NULL,'0',5.00,0,'ant-design:alert-outlined',1,
 0,0,0,'客户故障申报处理','admin',NOW(),NULL,NULL,0,0,NULL,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id`='2200000000000000006');

INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000101', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000001', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000101');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000102', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000002', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000102');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000103', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000003', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000103');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000104', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000004', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000104');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000105', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000005', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000105');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
SELECT '2200000000000000106', 'f6817f48af4fb3af11b9e8bf182f618b', '2200000000000000006', NULL, NOW(), '127.0.0.1' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_permission` WHERE `id`='2200000000000000106');

-- update-end---author:hejg ---date:2026-08-12 for：【一物一码】独立表与菜单-----------
