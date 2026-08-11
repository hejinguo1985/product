-- 对照草料：异常维修闭环 + 巡检类型
CREATE TABLE IF NOT EXISTS `insp_repair` (
  `id` varchar(36) NOT NULL,
  `record_id` varchar(36) DEFAULT NULL COMMENT '来源巡检记录ID',
  `equip_id` varchar(36) NOT NULL COMMENT '设备ID',
  `equip_code` varchar(64) DEFAULT NULL COMMENT '设备编码',
  `equip_name` varchar(200) DEFAULT NULL COMMENT '设备名称',
  `type_name` varchar(100) DEFAULT NULL COMMENT '设备类型',
  `exception_type` varchar(100) DEFAULT NULL COMMENT '异常类型',
  `title` varchar(200) DEFAULT NULL COMMENT '问题简述',
  `description` varchar(1000) DEFAULT NULL COMMENT '问题描述',
  `photos` varchar(1000) DEFAULT NULL COMMENT '现场照片',
  `status` varchar(20) DEFAULT '待处理' COMMENT '进度:待处理/维修中/已完成',
  `reporter` varchar(100) DEFAULT NULL COMMENT '上报人',
  `handler` varchar(100) DEFAULT NULL COMMENT '处理人',
  `handle_remark` varchar(1000) DEFAULT NULL COMMENT '处理说明',
  `report_time` datetime DEFAULT NULL COMMENT '上报时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  `create_by` varchar(50) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(50) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `sys_org_code` varchar(64) DEFAULT NULL,
  `tenant_id` int DEFAULT NULL COMMENT '租户ID',
  PRIMARY KEY (`id`),
  KEY `idx_repair_equip` (`equip_id`),
  KEY `idx_repair_status` (`status`),
  KEY `idx_repair_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备异常维修工单';

ALTER TABLE `insp_record` ADD COLUMN `insp_type` varchar(20) DEFAULT '日常巡检' COMMENT '巡检类型:日常巡检/定期保养/故障报修' AFTER `type_name`;
ALTER TABLE `insp_record` ADD COLUMN `exception_type` varchar(100) DEFAULT NULL COMMENT '异常类型' AFTER `result`;
