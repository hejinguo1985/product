-- 设备巡检：图片、图纸、参数信息
ALTER TABLE `insp_equipment` ADD COLUMN `images` text COMMENT '设备图片(多张,逗号分隔)' AFTER `remark`;
ALTER TABLE `insp_equipment` ADD COLUMN `drawings` text COMMENT '设备图纸/附件(多个,逗号分隔)' AFTER `images`;
ALTER TABLE `insp_equipment` ADD COLUMN `params_info` text COMMENT '参数信息' AFTER `drawings`;
