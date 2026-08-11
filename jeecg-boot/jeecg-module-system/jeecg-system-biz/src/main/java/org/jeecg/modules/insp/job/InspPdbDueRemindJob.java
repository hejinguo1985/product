package org.jeecg.modules.insp.job;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.insp.notify.InspNotifyService;
import org.jeecg.modules.insp.pdb.entity.InspPdbEquip;
import org.jeecg.modules.insp.pdb.service.IInspPdbEquipService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 配电箱巡检计划超期/即将超期系统通知（对照草料超期提醒）
 * cron 建议：0 0 8 * * ? （每天 8 点）
 */
@Slf4j
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
public class InspPdbDueRemindJob implements Job {

    @Autowired
    private IInspPdbEquipService equipService;
    @Autowired
    private InspNotifyService notifyService;

    @Override
    public void execute(JobExecutionContext context) {
        log.info("[配电箱巡检] 开始执行超期提醒任务");
        Date today = truncate(new Date());
        List<InspPdbEquip> list = equipService.lambdaQuery()
                .isNotNull(InspPdbEquip::getNextInspDate)
                .ne(InspPdbEquip::getStatus, "停用")
                .list();
        if (list == null || list.isEmpty()) {
            log.info("[配电箱巡检] 无待提醒设备");
            return;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        int dueSoon = 0;
        int overdue = 0;
        for (InspPdbEquip equip : list) {
            Date next = truncate(equip.getNextInspDate());
            if (next == null) {
                continue;
            }
            int remind = equip.getRemindDaysBefore() != null ? equip.getRemindDaysBefore() : 3;
            long diffDays = (next.getTime() - today.getTime()) / 86400000L;
            boolean isOverdue = next.before(today);
            boolean isDueSoon = !isOverdue && diffDays >= 0 && diffDays <= remind;
            if (!isOverdue && !isDueSoon) {
                continue;
            }
            if (isOverdue) {
                overdue++;
            } else {
                dueSoon++;
            }
            notifyService.notifyDuePlan(
                    equip.getEquipName(),
                    equip.getEquipCode(),
                    sdf.format(equip.getNextInspDate()),
                    isOverdue,
                    equip.getResponsible(),
                    equip.getRepairContact()
            );
        }
        // 汇总给 admin
        notifyService.notifyDueSummary(dueSoon, overdue, "admin");
        log.info("[配电箱巡检] 超期提醒完成 dueSoon={}, overdue={}", dueSoon, overdue);
    }

    private Date truncate(Date date) {
        if (date == null) {
            return null;
        }
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
