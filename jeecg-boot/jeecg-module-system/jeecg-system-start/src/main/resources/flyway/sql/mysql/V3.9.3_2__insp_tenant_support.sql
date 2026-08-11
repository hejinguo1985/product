-- 设备巡检：多租户字段
ALTER TABLE `insp_equip_type` ADD COLUMN `tenant_id` int DEFAULT NULL COMMENT '租户ID' AFTER `del_flag`;
ALTER TABLE `insp_equipment` ADD COLUMN `tenant_id` int DEFAULT NULL COMMENT '租户ID' AFTER `del_flag`;
ALTER TABLE `insp_check_item` ADD COLUMN `tenant_id` int DEFAULT NULL COMMENT '租户ID' AFTER `update_time`;
ALTER TABLE `insp_record` ADD COLUMN `tenant_id` int DEFAULT NULL COMMENT '租户ID' AFTER `sys_org_code`;
ALTER TABLE `insp_record_item` ADD COLUMN `tenant_id` int DEFAULT NULL COMMENT '租户ID' AFTER `remark`;

-- 示例数据归属默认租户 1000
UPDATE `insp_equip_type` SET `tenant_id` = 1000 WHERE `tenant_id` IS NULL;
UPDATE `insp_equipment` SET `tenant_id` = 1000 WHERE `tenant_id` IS NULL;
UPDATE `insp_check_item` SET `tenant_id` = 1000 WHERE `tenant_id` IS NULL;
UPDATE `insp_record` SET `tenant_id` = 1000 WHERE `tenant_id` IS NULL;
UPDATE `insp_record_item` SET `tenant_id` = 1000 WHERE `tenant_id` IS NULL;

-- 设备编码按租户唯一
ALTER TABLE `insp_equipment` DROP INDEX `uk_equip_code`;
ALTER TABLE `insp_equipment` ADD UNIQUE KEY `uk_tenant_equip_code` (`tenant_id`, `equip_code`);

CREATE INDEX `idx_insp_type_tenant` ON `insp_equip_type` (`tenant_id`);
CREATE INDEX `idx_insp_equip_tenant` ON `insp_equipment` (`tenant_id`);
CREATE INDEX `idx_insp_item_tenant` ON `insp_check_item` (`tenant_id`);
CREATE INDEX `idx_insp_record_tenant` ON `insp_record` (`tenant_id`);
CREATE INDEX `idx_insp_record_item_tenant` ON `insp_record_item` (`tenant_id`);
