-- 设备图片/图纸支持多文件（加长存储）
ALTER TABLE `insp_equipment` MODIFY COLUMN `images` text COMMENT '设备图片(多张,逗号分隔)';
ALTER TABLE `insp_equipment` MODIFY COLUMN `drawings` text COMMENT '设备图纸/附件(多个,逗号分隔)';
