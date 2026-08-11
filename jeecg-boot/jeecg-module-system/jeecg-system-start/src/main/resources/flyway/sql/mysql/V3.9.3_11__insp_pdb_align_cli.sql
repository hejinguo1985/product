-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检能力-----------

-- 台账：维修联系人、提前提醒天数
SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='insp_pdb_equip' AND COLUMN_NAME='repair_contact'),
    'SELECT 1',
    'ALTER TABLE `insp_pdb_equip`
      ADD COLUMN `repair_contact` varchar(100) NULL COMMENT ''维修负责人/联系人'' AFTER `responsible`,
      ADD COLUMN `remind_days_before` int DEFAULT 3 COMMENT ''超期前提醒天数'' AFTER `insp_cycle_days`'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 巡检记录：定位与留痕
SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='insp_pdb_record' AND COLUMN_NAME='gps_lat'),
    'SELECT 1',
    'ALTER TABLE `insp_pdb_record`
      ADD COLUMN `gps_lat` varchar(32) NULL COMMENT ''纬度'' AFTER `photos`,
      ADD COLUMN `gps_lng` varchar(32) NULL COMMENT ''经度'' AFTER `gps_lat`,
      ADD COLUMN `gps_address` varchar(255) NULL COMMENT ''定位地址'' AFTER `gps_lng`,
      ADD COLUMN `client_info` varchar(255) NULL COMMENT ''终端信息'' AFTER `gps_address`'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 检查项：异常是否必拍
SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='insp_pdb_check_item' AND COLUMN_NAME='require_photo'),
    'SELECT 1',
    'ALTER TABLE `insp_pdb_check_item`
      ADD COLUMN `require_photo` tinyint(1) DEFAULT 0 COMMENT ''异常时是否必拍'' AFTER `required`'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 维修工单：验收闭环
SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='insp_pdb_repair' AND COLUMN_NAME='accept_result'),
    'SELECT 1',
    'ALTER TABLE `insp_pdb_repair`
      ADD COLUMN `handle_photos` varchar(1000) NULL COMMENT ''维修过程照片'' AFTER `handle_remark`,
      ADD COLUMN `acceptor` varchar(100) NULL COMMENT ''验收人'' AFTER `handle_photos`,
      ADD COLUMN `accept_result` varchar(20) NULL COMMENT ''验收结果:通过/驳回'' AFTER `acceptor`,
      ADD COLUMN `accept_remark` varchar(1000) NULL COMMENT ''验收说明'' AFTER `accept_result`,
      ADD COLUMN `accept_photos` varchar(1000) NULL COMMENT ''验收照片'' AFTER `accept_remark`,
      ADD COLUMN `accept_time` datetime NULL COMMENT ''验收时间'' AFTER `accept_photos`,
      MODIFY COLUMN `status` varchar(20) DEFAULT ''待处理'' COMMENT ''待处理/维修中/待验收/已完成'''
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `insp_pdb_equip` SET `remind_days_before` = 3 WHERE `remind_days_before` IS NULL;
UPDATE `insp_pdb_equip` SET `repair_contact` = `responsible` WHERE `repair_contact` IS NULL AND `responsible` IS NOT NULL;

-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检能力-----------
