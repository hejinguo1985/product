package org.jeecg.modules.insp.notify;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.dto.message.MessageDTO;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.constant.enums.NoticeTypeEnum;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 巡检系统通知（对照草料：异常提醒 / 维修跟进 / 超期提醒；当前仅写入系统通知）
 */
@Slf4j
@Service
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
public class InspNotifyService {

    public static final String MODULE_GENERAL = "通用巡检";
    public static final String MODULE_PDB = "配电箱巡检";

    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private ISysUserService userService;

    /**
     * 异常/报修：提醒责任人、维修联系人
     */
    public void notifyAbnormal(String module, String equipName, String equipCode,
                               String exceptionType, String inspector, String inspType,
                               String... recipientHints) {
        String title = "【" + module + "】设备异常提醒";
        String content = String.format(
                "设备「%s」(%s) 提交了%s，结果异常。<br/>异常类型：%s<br/>巡检/报修人：%s<br/>请及时登录系统跟进维修闭环。",
                nullToDash(equipName),
                nullToDash(equipCode),
                StringUtils.defaultIfBlank(inspType, "巡检"),
                nullToDash(exceptionType),
                nullToDash(inspector)
        );
        sendToHints(title, content, recipientHints);
    }

    /**
     * 维修进度变更：待验收 / 已完成 / 驳回等
     */
    public void notifyRepairProgress(String module, String equipName, String equipCode,
                                     String status, String handler, String remark,
                                     String... recipientHints) {
        String title = "【" + module + "】维修进度更新";
        String content = String.format(
                "设备「%s」(%s) 维修工单状态已更新为「%s」。<br/>处理人：%s<br/>说明：%s<br/>请登录系统查看详情。",
                nullToDash(equipName),
                nullToDash(equipCode),
                nullToDash(status),
                nullToDash(handler),
                nullToDash(remark)
        );
        sendToHints(title, content, recipientHints);
    }

    /**
     * 超期/即将超期提醒（配电箱计划）
     */
    public void notifyDuePlan(String equipName, String equipCode, String nextInspDate,
                              boolean overdue, String... recipientHints) {
        String tag = overdue ? "已超期" : "即将超期";
        String title = "【" + MODULE_PDB + "】巡检计划" + tag + "提醒";
        String content = String.format(
                "配电箱「%s」(%s) 巡检计划%s。<br/>下次巡检日期：%s<br/>请尽快安排巡检/保养，避免漏检。",
                nullToDash(equipName),
                nullToDash(equipCode),
                tag,
                nullToDash(nextInspDate)
        );
        sendToHints(title, content, recipientHints);
    }

    /**
     * 汇总超期提醒（发给管理员）
     */
    public void notifyDueSummary(int dueSoonCount, int overdueCount, String... recipientHints) {
        if (dueSoonCount <= 0 && overdueCount <= 0) {
            return;
        }
        String title = "【" + MODULE_PDB + "】巡检计划日报";
        String content = String.format(
                "配电箱巡检计划提醒：即将超期 <b>%d</b> 台，已超期 <b>%d</b> 台。<br/>请登录「配电箱巡检」看板安排人员保养。",
                dueSoonCount, overdueCount
        );
        sendToHints(title, content, recipientHints);
    }

    public void sendToHints(String title, String content, String... recipientHints) {
        String toUser = resolveToUserCsv(recipientHints);
        if (StringUtils.isBlank(toUser)) {
            log.warn("[巡检通知] 未解析到接收人，跳过发送。title={}", title);
            return;
        }
        try {
            MessageDTO message = new MessageDTO("system", toUser, title, content);
            message.setCategory(CommonConstant.MSG_CATEGORY_2);
            message.setNoticeType(NoticeTypeEnum.NOTICE_TYPE_SYSTEM.getValue());
            sysBaseAPI.sendSysAnnouncement(message);
            log.info("[巡检通知] 已发送系统通知 to={}, title={}", toUser, title);
        } catch (Exception e) {
            log.error("[巡检通知] 发送失败 title=" + title, e);
        }
    }

    /**
     * 将姓名/用户名提示解析为 username 列表（逗号分隔），找不到时回退 admin
     */
    public String resolveToUserCsv(String... hints) {
        Set<String> usernames = new LinkedHashSet<>();
        if (hints != null) {
            for (String hint : hints) {
                if (StringUtils.isBlank(hint)) {
                    continue;
                }
                for (String part : hint.split("[,，;；\\s]+")) {
                    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】重名用户全部通知-----------
                    usernames.addAll(resolveAll(part.trim()));
                    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】重名用户全部通知-----------
                }
            }
        }
        if (usernames.isEmpty()) {
            SysUser admin = userService.getUserByName("admin");
            if (admin != null) {
                usernames.add("admin");
            }
        }
        return usernames.stream().collect(Collectors.joining(","));
    }

    /**
     * 解析接收人：优先按用户名精确匹配；否则按真实姓名匹配。
     * 真实姓名重复时，同名有效用户全部加入接收列表。
     */
    private Set<String> resolveAll(String hint) {
        Set<String> result = new LinkedHashSet<>();
        if (StringUtils.isBlank(hint)) {
            return result;
        }
        SysUser byName = userService.getUserByName(hint);
        if (byName != null && StringUtils.isNotBlank(byName.getUsername())) {
            result.add(byName.getUsername());
            return result;
        }
        List<SysUser> byReal = userService.list(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRealname, hint)
                .eq(SysUser::getDelFlag, 0)
                .last("limit 50"));
        if (byReal != null) {
            for (SysUser u : byReal) {
                if (u != null && StringUtils.isNotBlank(u.getUsername())) {
                    result.add(u.getUsername());
                }
            }
        }
        return result;
    }

    private String nullToDash(String v) {
        return StringUtils.isBlank(v) ? "-" : v;
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
