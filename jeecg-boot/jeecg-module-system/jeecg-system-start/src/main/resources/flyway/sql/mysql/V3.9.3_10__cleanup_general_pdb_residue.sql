-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】清理通用表对配电箱的残留耦合-----------
-- 通用「电气设备」备注不再交叉引用配电箱功能
UPDATE `insp_equip_type`
SET `remark` = 'UPS、开关柜等'
WHERE `id` = '2101000000000000002';

-- 确保通用侧不再残留配电箱类型/台账/检查项
DELETE FROM `insp_check_item` WHERE `type_id` = '2101000000000000005';
DELETE FROM `insp_equipment` WHERE `type_id` = '2101000000000000005' OR `type_name` = '配电箱';
DELETE FROM `insp_equip_type` WHERE `id` = '2101000000000000005' OR `type_code` = 'PDB';

-- 若历史上误加到 insp_equipment 的配电箱专属列仍在，则删除
SET @drop_sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='insp_equipment' AND COLUMN_NAME='pdb_grade'),
    'ALTER TABLE `insp_equipment`
      DROP COLUMN `pdb_grade`,
      DROP COLUMN `voltage_level`,
      DROP COLUMN `circuit_count`,
      DROP COLUMN `box_model`,
      DROP COLUMN `protect_level`,
      DROP COLUMN `site_type`,
      DROP COLUMN `insp_cycle_days`,
      DROP COLUMN `next_insp_date`',
    'SELECT 1'
  )
);
PREPARE stmt FROM @drop_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】清理通用表对配电箱的残留耦合-----------
