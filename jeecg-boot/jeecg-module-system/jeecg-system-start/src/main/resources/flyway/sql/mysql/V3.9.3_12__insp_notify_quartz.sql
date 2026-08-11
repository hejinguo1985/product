-- update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱超期提醒定时任务-----------
-- 配电箱巡检计划超期/即将超期系统通知（每天 08:00）
-- 若已存在同名任务则跳过
INSERT INTO `sys_quartz_job` (`id`, `create_by`, `create_time`, `del_flag`, `update_by`, `update_time`, `job_class_name`, `cron_expression`, `parameter`, `description`, `status`)
SELECT 'insp_pdb_due_remind_job', 'admin', NOW(), 0, NULL, NULL,
       'org.jeecg.modules.insp.job.InspPdbDueRemindJob',
       '0 0 8 * * ?',
       NULL,
       '配电箱巡检-超期/即将超期系统通知',
       0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `sys_quartz_job` WHERE `job_class_name` = 'org.jeecg.modules.insp.job.InspPdbDueRemindJob' AND `del_flag` = 0
);
-- update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱超期提醒定时任务-----------
