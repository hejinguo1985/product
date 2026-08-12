package org.jeecg.modules.asset.notify;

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
 * 一物一码系统通知
 */
@Slf4j
@Service
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】故障申报与进度通知-----------
public class AssetNotifyService {

    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private ISysUserService userService;

    /**
     * 故障申报：通知设备责任人 + admin
     */
    public void notifyFaultReport(String equipName, String equipCode, String faultType,
                                  String reporter, String description, String... recipientHints) {
        String title = "【一物一码】设备故障申报";
        String content = String.format(
                "设备「%s」(%s) 收到客户故障申报。<br/>故障类型：%s<br/>申报人：%s<br/>描述：%s<br/>请及时登录系统处理。",
                nullToDash(equipName),
                nullToDash(equipCode),
                nullToDash(faultType),
                nullToDash(reporter),
                nullToDash(description)
        );
        sendToHints(title, content, recipientHints);
    }

    /**
     * 故障处理进度：通知申报人 reporter_username
     */
    public void notifyFaultProgress(String equipName, String equipCode, String status,
                                    String handler, String handleRemark, String... recipientHints) {
        String title = "【一物一码】故障处理进度更新";
        String content = String.format(
                "设备「%s」(%s) 故障工单状态已更新为「%s」。<br/>处理人：%s<br/>说明：%s<br/>请登录系统查看详情。",
                nullToDash(equipName),
                nullToDash(equipCode),
                nullToDash(status),
                nullToDash(handler),
                nullToDash(handleRemark)
        );
        sendToHints(title, content, recipientHints);
    }

    public void sendToHints(String title, String content, String... recipientHints) {
        String toUser = resolveToUserCsv(recipientHints);
        if (StringUtils.isBlank(toUser)) {
            log.warn("[一物一码通知] 未解析到接收人，跳过发送。title={}", title);
            return;
        }
        try {
            MessageDTO message = new MessageDTO("system", toUser, title, content);
            message.setCategory(CommonConstant.MSG_CATEGORY_2);
            message.setNoticeType(NoticeTypeEnum.NOTICE_TYPE_SYSTEM.getValue());
            sysBaseAPI.sendSysAnnouncement(message);
            log.info("[一物一码通知] 已发送系统通知 to={}, title={}", toUser, title);
        } catch (Exception e) {
            log.error("[一物一码通知] 发送失败 title=" + title, e);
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
                    usernames.addAll(resolveAll(part.trim()));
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
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】故障申报与进度通知-----------
