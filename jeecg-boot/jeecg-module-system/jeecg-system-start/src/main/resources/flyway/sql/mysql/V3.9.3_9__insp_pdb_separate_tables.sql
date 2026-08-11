-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表（与通用巡检解耦）-----------

CREATE TABLE IF NOT EXISTS `insp_pdb_equip` (
  `id` varchar(36) NOT NULL,
  `equip_code` varchar(64) NOT NULL COMMENT '设备编码/二维码',
  `equip_name` varchar(200) NOT NULL COMMENT '配电箱名称',
  `pdb_grade` varchar(32) DEFAULT NULL COMMENT '级别:一级/二级/三级',
  `site_type` varchar(32) DEFAULT NULL COMMENT '场所:建筑工地/车间工厂/住宅小区',
  `location` varchar(200) DEFAULT NULL COMMENT '安装位置',
  `status` varchar(20) DEFAULT '正常' COMMENT '运行状态:正常/异常/停用',
  `responsible` varchar(100) DEFAULT NULL COMMENT '责任人',
  `voltage_level` varchar(64) DEFAULT NULL COMMENT '电压等级',
  `circuit_count` int DEFAULT NULL COMMENT '回路数',
  `box_model` varchar(64) DEFAULT NULL COMMENT '箱体型号',
  `protect_level` varchar(32) DEFAULT NULL COMMENT '防护等级',
  `insp_cycle_days` int DEFAULT NULL COMMENT '巡检周期(天)',
  `next_insp_date` date DEFAULT NULL COMMENT '下次巡检日期',
  `last_insp_time` datetime DEFAULT NULL COMMENT '最近巡检时间',
  `last_insp_result` varchar(20) DEFAULT NULL COMMENT '最近巡检结果',
  `images` text COMMENT '现场照片',
  `drawings` text COMMENT '制度/接线图',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `params_info` text COMMENT '其他说明',
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `sys_org_code` varchar(64) DEFAULT NULL,
  `del_flag` tinyint(1) DEFAULT 0,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pdb_tenant_code` (`tenant_id`, `equip_code`),
  KEY `idx_pdb_equip_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配电箱巡检-台账';

CREATE TABLE IF NOT EXISTS `insp_pdb_check_item` (
  `id` varchar(36) NOT NULL,
  `item_name` varchar(200) NOT NULL COMMENT '检查项名称',
  `item_type` varchar(20) DEFAULT 'radio' COMMENT 'radio/text',
  `options` varchar(500) DEFAULT '正常,异常',
  `required` tinyint(1) DEFAULT 1,
  `sort_no` int DEFAULT 0,
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_pdb_item_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配电箱巡检-检查项';

CREATE TABLE IF NOT EXISTS `insp_pdb_record` (
  `id` varchar(36) NOT NULL,
  `equip_id` varchar(36) NOT NULL,
  `equip_code` varchar(64) DEFAULT NULL,
  `equip_name` varchar(200) DEFAULT NULL,
  `insp_type` varchar(50) DEFAULT NULL COMMENT '日常巡检/定期保养/故障报修',
  `result` varchar(20) DEFAULT NULL,
  `exception_type` varchar(100) DEFAULT NULL,
  `inspector` varchar(100) DEFAULT NULL,
  `insp_time` datetime DEFAULT NULL,
  `location` varchar(200) DEFAULT NULL,
  `remark` varchar(1000) DEFAULT NULL,
  `photos` varchar(1000) DEFAULT NULL,
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `sys_org_code` varchar(64) DEFAULT NULL,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_pdb_record_equip` (`equip_id`),
  KEY `idx_pdb_record_time` (`insp_time`),
  KEY `idx_pdb_record_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配电箱巡检-记录';

CREATE TABLE IF NOT EXISTS `insp_pdb_record_item` (
  `id` varchar(36) NOT NULL,
  `record_id` varchar(36) NOT NULL,
  `item_id` varchar(36) DEFAULT NULL,
  `item_name` varchar(200) DEFAULT NULL,
  `item_value` varchar(500) DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_pdb_ri_record` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配电箱巡检-记录明细';

CREATE TABLE IF NOT EXISTS `insp_pdb_repair` (
  `id` varchar(36) NOT NULL,
  `record_id` varchar(36) DEFAULT NULL,
  `equip_id` varchar(36) DEFAULT NULL,
  `equip_code` varchar(64) DEFAULT NULL,
  `equip_name` varchar(200) DEFAULT NULL,
  `exception_type` varchar(100) DEFAULT NULL,
  `title` varchar(200) DEFAULT NULL,
  `description` varchar(1000) DEFAULT NULL,
  `photos` varchar(1000) DEFAULT NULL,
  `status` varchar(20) DEFAULT '待处理' COMMENT '待处理/维修中/已完成',
  `reporter` varchar(100) DEFAULT NULL,
  `handler` varchar(100) DEFAULT NULL,
  `handle_remark` varchar(1000) DEFAULT NULL,
  `report_time` datetime DEFAULT NULL,
  `finish_time` datetime DEFAULT NULL,
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `sys_org_code` varchar(64) DEFAULT NULL,
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_pdb_repair_equip` (`equip_id`),
  KEY `idx_pdb_repair_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配电箱巡检-异常跟进';

-- 默认检查项
INSERT INTO `insp_pdb_check_item` (`id`,`item_name`,`item_type`,`options`,`required`,`sort_no`,`create_by`,`create_time`,`tenant_id`)
SELECT * FROM (
  SELECT '2202000000000000051' AS id,'柜门关闭完好、锁具正常' AS item_name,'radio' AS item_type,'正常,异常' AS options,1 AS required,1 AS sort_no,'admin' AS create_by,NOW() AS create_time,1000 AS tenant_id
  UNION ALL SELECT '2202000000000000052','指示灯/仪表显示正常','radio','正常,异常',1,2,'admin',NOW(),1000
  UNION ALL SELECT '2202000000000000053','无异味、异响、过热','radio','正常,异常',1,3,'admin',NOW(),1000
  UNION ALL SELECT '2202000000000000054','接地线连接牢固','radio','正常,异常',1,4,'admin',NOW(),1000
  UNION ALL SELECT '2202000000000000055','漏电保护动作可靠','radio','正常,异常',1,5,'admin',NOW(),1000
  UNION ALL SELECT '2202000000000000056','线路标识清晰完整','radio','正常,异常',1,6,'admin',NOW(),1000
  UNION ALL SELECT '2202000000000000057','周边环境整洁无杂物','radio','正常,异常',1,7,'admin',NOW(),1000
  UNION ALL SELECT '2202000000000000058','异常说明','text','',0,8,'admin',NOW(),1000
) t
WHERE NOT EXISTS (SELECT 1 FROM `insp_pdb_check_item` WHERE `id`='2202000000000000051');

-- 示例配电箱
INSERT INTO `insp_pdb_equip` (
  `id`,`equip_code`,`equip_name`,`pdb_grade`,`site_type`,`location`,`status`,`responsible`,
  `voltage_level`,`circuit_count`,`box_model`,`protect_level`,`insp_cycle_days`,`next_insp_date`,
  `create_by`,`create_time`,`del_flag`,`tenant_id`
)
SELECT * FROM (
  SELECT '2203000000000000011' AS id,'EQ-PDB-001' AS equip_code,'一级配电箱PDB-A01' AS equip_name,'一级' AS pdb_grade,'建筑工地' AS site_type,'一号楼配电间A区' AS location,'正常' AS status,'李四' AS responsible,'380V' AS voltage_level,12 AS circuit_count,'XL-21' AS box_model,'IP54' AS protect_level,30 AS insp_cycle_days,DATE_ADD(CURDATE(), INTERVAL 30 DAY) AS next_insp_date,'admin' AS create_by,NOW() AS create_time,0 AS del_flag,1000 AS tenant_id
  UNION ALL SELECT '2203000000000000012','EQ-PDB-002','二级配电箱PDB-B02','二级','建筑工地','施工区临电B区','正常','李四','220/380V',8,'JXF','IP44',15,DATE_ADD(CURDATE(), INTERVAL 15 DAY),'admin',NOW(),0,1000
  UNION ALL SELECT '2203000000000000013','EQ-PDB-003','三级配电箱PDB-C03','三级','车间工厂','车间东侧作业面','正常','王五','220V',6,'PZ30','IP30',7,DATE_ADD(CURDATE(), INTERVAL 7 DAY),'admin',NOW(),0,1000
) t
WHERE NOT EXISTS (SELECT 1 FROM `insp_pdb_equip` WHERE `id`='2203000000000000011');

-- 清理通用表中可能残留的配电箱数据（历史混用遗留）
DELETE FROM `insp_repair` WHERE `type_name` = '配电箱';
DELETE FROM `insp_record_item` WHERE `record_id` IN (SELECT `id` FROM `insp_record` WHERE `type_name` = '配电箱' OR `type_id`='2101000000000000005');
DELETE FROM `insp_record` WHERE `type_name` = '配电箱' OR `type_id`='2101000000000000005';
DELETE FROM `insp_check_item` WHERE `type_id`='2101000000000000005';
DELETE FROM `insp_equipment` WHERE `type_id`='2101000000000000005' OR `type_name`='配电箱';
DELETE FROM `insp_equip_type` WHERE `id`='2101000000000000005' OR `type_code`='PDB';

-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表（与通用巡检解耦）-----------
