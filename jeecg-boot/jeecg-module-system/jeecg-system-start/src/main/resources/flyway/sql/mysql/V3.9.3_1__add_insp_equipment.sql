-- 设备巡检：表结构、菜单、示例数据

-- ----------------------------
-- 设备类型
-- ----------------------------
CREATE TABLE IF NOT EXISTS `insp_equip_type` (
  `id` varchar(36) NOT NULL,
  `type_code` varchar(64) DEFAULT NULL COMMENT '类型编码',
  `type_name` varchar(100) NOT NULL COMMENT '类型名称',
  `icon` varchar(100) DEFAULT NULL COMMENT '图标',
  `sort_no` int DEFAULT 0 COMMENT '排序',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `sys_org_code` varchar(64) DEFAULT NULL,
  `del_flag` tinyint(1) DEFAULT 0,
  `tenant_id` int DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_type_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检设备类型';

-- ----------------------------
-- 设备台账
-- ----------------------------
CREATE TABLE IF NOT EXISTS `insp_equipment` (
  `id` varchar(36) NOT NULL,
  `equip_code` varchar(64) NOT NULL COMMENT '设备编码/二维码内容',
  `equip_name` varchar(200) NOT NULL COMMENT '设备名称',
  `type_id` varchar(36) DEFAULT NULL COMMENT '设备类型ID',
  `type_name` varchar(100) DEFAULT NULL COMMENT '设备类型名称',
  `location` varchar(200) DEFAULT NULL COMMENT '安装位置',
  `status` varchar(20) DEFAULT '正常' COMMENT '设备状态:正常/异常/停用',
  `responsible` varchar(100) DEFAULT NULL COMMENT '责任人',
  `last_insp_time` datetime DEFAULT NULL COMMENT '最近巡检时间',
  `last_insp_result` varchar(20) DEFAULT NULL COMMENT '最近巡检结果',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `images` text COMMENT '设备图片(多张,逗号分隔)',
  `drawings` text COMMENT '设备图纸/附件(多个,逗号分隔)',
  `params_info` text COMMENT '参数信息',
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `sys_org_code` varchar(64) DEFAULT NULL,
  `del_flag` tinyint(1) DEFAULT 0,
  `tenant_id` int DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_equip_code` (`tenant_id`, `equip_code`),
  KEY `idx_type_id` (`type_id`),
  KEY `idx_equip_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检设备台账';

-- ----------------------------
-- 巡检检查项（按设备类型）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `insp_check_item` (
  `id` varchar(36) NOT NULL,
  `type_id` varchar(36) NOT NULL COMMENT '设备类型ID',
  `item_name` varchar(200) NOT NULL COMMENT '检查项名称',
  `item_type` varchar(20) DEFAULT 'radio' COMMENT '控件类型:radio/text',
  `options` varchar(500) DEFAULT '正常,异常' COMMENT '选项，逗号分隔',
  `required` tinyint(1) DEFAULT 1 COMMENT '是否必填',
  `sort_no` int DEFAULT 0 COMMENT '排序',
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `tenant_id` int DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_type_id` (`type_id`),
  KEY `idx_item_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检检查项';

-- ----------------------------
-- 巡检记录
-- ----------------------------
CREATE TABLE IF NOT EXISTS `insp_record` (
  `id` varchar(36) NOT NULL,
  `equip_id` varchar(36) NOT NULL COMMENT '设备ID',
  `equip_code` varchar(64) DEFAULT NULL COMMENT '设备编码',
  `equip_name` varchar(200) DEFAULT NULL COMMENT '设备名称',
  `type_id` varchar(36) DEFAULT NULL COMMENT '设备类型ID',
  `type_name` varchar(100) DEFAULT NULL COMMENT '设备类型名称',
  `result` varchar(20) DEFAULT NULL COMMENT '巡检结果:正常/异常',
  `inspector` varchar(100) DEFAULT NULL COMMENT '巡检人',
  `insp_time` datetime DEFAULT NULL COMMENT '巡检时间',
  `location` varchar(200) DEFAULT NULL COMMENT '巡检位置',
  `remark` varchar(1000) DEFAULT NULL COMMENT '备注说明',
  `photos` varchar(1000) DEFAULT NULL COMMENT '现场照片',
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `sys_org_code` varchar(64) DEFAULT NULL,
  `tenant_id` int DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_equip_id` (`equip_id`),
  KEY `idx_insp_time` (`insp_time`),
  KEY `idx_record_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检记录';

-- ----------------------------
-- 巡检记录明细
-- ----------------------------
CREATE TABLE IF NOT EXISTS `insp_record_item` (
  `id` varchar(36) NOT NULL,
  `record_id` varchar(36) NOT NULL COMMENT '巡检记录ID',
  `item_id` varchar(36) DEFAULT NULL COMMENT '检查项ID',
  `item_name` varchar(200) DEFAULT NULL COMMENT '检查项名称',
  `item_value` varchar(500) DEFAULT NULL COMMENT '检查结果值',
  `remark` varchar(500) DEFAULT NULL COMMENT '说明',
  `tenant_id` int DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_record_id` (`record_id`),
  KEY `idx_record_item_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检记录明细';

-- ----------------------------
-- 菜单：设备巡检 / 通用巡检
-- ----------------------------
INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
VALUES
('2100000000000000001','','设备巡检','/insp','layouts/default/index',1,NULL,NULL,
 0,NULL,'0',8.00,0,'ant-design:qrcode-outlined',0,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,NULL,0);

INSERT INTO `sys_permission`
(`id`,`parent_id`,`name`,`url`,`component`,`is_route`,`component_name`,`redirect`,
 `menu_type`,`perms`,`perms_type`,`sort_no`,`always_show`,`icon`,`is_leaf`,
 `keep_alive`,`hidden`,`hide_tab`,`description`,`create_by`,`create_time`,
 `update_by`,`update_time`,`del_flag`,`rule_flag`,`status`,`internal_or_external`)
VALUES
('2100000000000000002','2100000000000000001','通用巡检','/insp/general','insp/general/index',1,NULL,NULL,
 1,NULL,'0',1.00,0,'ant-design:scan-outlined',1,
 0,0,0,NULL,'admin',NOW(),NULL,NULL,0,0,NULL,0);

-- 授权给 admin 角色
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
VALUES ('2100000000000000101', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000001', NULL, NOW(), '127.0.0.1');
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`, `data_rule_ids`, `operate_date`, `operate_ip`)
VALUES ('2100000000000000102', 'f6817f48af4fb3af11b9e8bf182f618b', '2100000000000000002', NULL, NOW(), '127.0.0.1');

-- ----------------------------
-- 示例设备类型
-- ----------------------------
INSERT INTO `insp_equip_type` (`id`,`type_code`,`type_name`,`icon`,`sort_no`,`remark`,`create_by`,`create_time`,`del_flag`,`tenant_id`) VALUES
('2101000000000000001','FIRE','消防器材','ant-design:fire-outlined',1,'灭火器、消火栓等','admin',NOW(),0,1000),
('2101000000000000002','ELEC','电气设备','ant-design:thunderbolt-outlined',2,'UPS、开关柜等','admin',NOW(),0,1000),
('2101000000000000003','HVAC','暖通空调','ant-design:cloud-outlined',3,'空调、风机等','admin',NOW(),0,1000),
('2101000000000000004','SAFE','安防设施','ant-design:security-scan-outlined',4,'摄像头、门禁等','admin',NOW(),0,1000);

-- 消防检查项
INSERT INTO `insp_check_item` (`id`,`type_id`,`item_name`,`item_type`,`options`,`required`,`sort_no`,`create_by`,`create_time`,`tenant_id`) VALUES
('2102000000000000001','2101000000000000001','外观完好无破损','radio','正常,异常',1,1,'admin',NOW(),1000),
('2102000000000000002','2101000000000000001','压力表指针在绿区','radio','正常,异常',1,2,'admin',NOW(),1000),
('2102000000000000003','2101000000000000001','摆放位置正确畅通','radio','正常,异常',1,3,'admin',NOW(),1000),
('2102000000000000004','2101000000000000001','铅封/插销完好','radio','正常,异常',1,4,'admin',NOW(),1000),
('2102000000000000005','2101000000000000001','异常说明','text','',0,5,'admin',NOW(),1000);

-- 电气检查项
INSERT INTO `insp_check_item` (`id`,`type_id`,`item_name`,`item_type`,`options`,`required`,`sort_no`,`create_by`,`create_time`,`tenant_id`) VALUES
('2102000000000000011','2101000000000000002','柜门关闭完好','radio','正常,异常',1,1,'admin',NOW(),1000),
('2102000000000000012','2101000000000000002','指示灯/仪表正常','radio','正常,异常',1,2,'admin',NOW(),1000),
('2102000000000000013','2101000000000000002','无异味异响发热','radio','正常,异常',1,3,'admin',NOW(),1000),
('2102000000000000014','2101000000000000002','线路标识清晰','radio','正常,异常',1,4,'admin',NOW(),1000),
('2102000000000000015','2101000000000000002','异常说明','text','',0,5,'admin',NOW(),1000);

-- 暖通检查项
INSERT INTO `insp_check_item` (`id`,`type_id`,`item_name`,`item_type`,`options`,`required`,`sort_no`,`create_by`,`create_time`,`tenant_id`) VALUES
('2102000000000000021','2101000000000000003','运行状态正常','radio','正常,异常',1,1,'admin',NOW(),1000),
('2102000000000000022','2101000000000000003','滤网清洁无堵塞','radio','正常,异常',1,2,'admin',NOW(),1000),
('2102000000000000023','2101000000000000003','排水畅通无渗漏','radio','正常,异常',1,3,'admin',NOW(),1000),
('2102000000000000024','2101000000000000003','异常说明','text','',0,4,'admin',NOW(),1000);

-- 安防检查项
INSERT INTO `insp_check_item` (`id`,`type_id`,`item_name`,`item_type`,`options`,`required`,`sort_no`,`create_by`,`create_time`,`tenant_id`) VALUES
('2102000000000000031','2101000000000000004','设备在线可用','radio','正常,异常',1,1,'admin',NOW(),1000),
('2102000000000000032','2101000000000000004','画面/信号清晰','radio','正常,异常',1,2,'admin',NOW(),1000),
('2102000000000000033','2101000000000000004','外观无损坏','radio','正常,异常',1,3,'admin',NOW(),1000),
('2102000000000000034','2101000000000000004','异常说明','text','',0,4,'admin',NOW(),1000);

-- 示例设备
INSERT INTO `insp_equipment` (`id`,`equip_code`,`equip_name`,`type_id`,`type_name`,`location`,`status`,`responsible`,`create_by`,`create_time`,`del_flag`,`tenant_id`) VALUES
('2103000000000000001','EQ-FIRE-001','一号楼灭火器A01','2101000000000000001','消防器材','一号楼1F大厅东侧','正常','张三','admin',NOW(),0,1000),
('2103000000000000002','EQ-FIRE-002','一号楼消火栓B01','2101000000000000001','消防器材','一号楼2F楼梯口','正常','张三','admin',NOW(),0,1000),
('2103000000000000003','EQ-ELEC-001','UPS电源UPS-01','2101000000000000002','电气设备','一号楼弱电间','正常','李四','admin',NOW(),0,1000),
('2103000000000000004','EQ-HVAC-001','中央空调AHU-01','2101000000000000003','暖通空调','一号楼机房','正常','王五','admin',NOW(),0,1000),
('2103000000000000005','EQ-SAFE-001','监控摄像头CAM-01','2101000000000000004','安防设施','一号楼大门','正常','赵六','admin',NOW(),0,1000);
