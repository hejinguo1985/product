-- update-begin---author:hejg ---date:2026-08-12 for：【数据权限】若依式角色数据范围-----------

-- 角色表增加数据范围字段（1全部 2自定义 3本部门 4本部门及以下 5仅本人）
SET @col := (SELECT COUNT(1) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_role' AND COLUMN_NAME = 'data_scope');
SET @sql := IF(@col = 0, 'ALTER TABLE `sys_role` ADD COLUMN `data_scope` varchar(1) DEFAULT ''1'' COMMENT ''数据范围(1全部 2自定义 3本部门 4本部门及以下 5仅本人)'' AFTER `description`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `sys_role` SET `data_scope` = '1' WHERE `data_scope` IS NULL OR `data_scope` = '';

CREATE TABLE IF NOT EXISTS `sys_role_depart` (
  `id` varchar(32) NOT NULL,
  `role_id` varchar(32) NOT NULL COMMENT '角色id',
  `depart_id` varchar(32) NOT NULL COMMENT '部门id',
  PRIMARY KEY (`id`),
  KEY `idx_srd_role` (`role_id`),
  KEY `idx_srd_depart` (`depart_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色自定义数据权限-部门';

-- 清理此前挂在菜单上的「本部门及以下」规则勾选（改为角色级配置）
UPDATE `sys_role_permission`
SET `data_rule_ids` = NULL
WHERE `permission_id` IN (
  '2200000000000000002','2200000000000000003','2200000000000000004',
  '2200000000000000005','2200000000000000006',
  '2100000000000000002','2100000000000000003'
);

DELETE FROM `sys_permission_data_rule`
WHERE `id` IN (
  '2200000000000000702','2200000000000000703','2200000000000000704',
  '2200000000000000705','2200000000000000706',
  '2100000000000000702','2100000000000000703'
);

-- update-end---author:hejg ---date:2026-08-12 for：【数据权限】若依式角色数据范围-----------
