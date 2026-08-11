package org.jeecg.modules.insp.pdb.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.config.TenantContext;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.modules.insp.pdb.entity.InspPdbCheckItem;
import org.jeecg.modules.insp.pdb.entity.InspPdbEquip;
import org.jeecg.modules.insp.pdb.entity.InspPdbRecord;
import org.jeecg.modules.insp.pdb.service.IInspPdbCheckItemService;
import org.jeecg.modules.insp.pdb.service.IInspPdbEquipService;
import org.jeecg.modules.insp.pdb.service.IInspPdbRecordService;
import org.jeecg.modules.insp.pdb.vo.InspPdbSubmitVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 配电箱巡检公开接口（微信扫码 H5）
 */
@Slf4j
@Tag(name = "配电箱巡检公开接口")
@RestController
@RequestMapping("/insp/pdb/public")
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public class InspPdbPublicController {

    @Autowired
    private IInspPdbEquipService equipService;
    @Autowired
    private IInspPdbRecordService recordService;
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
    @Autowired
    private IInspPdbCheckItemService checkItemService;
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------

    @IgnoreAuth
    @Operation(summary = "H5扫码-配电箱设备档案")
    @GetMapping("/equipDetail")
    public Result<Map<String, Object>> equipDetail(@RequestParam(name = "equipCode") String equipCode,
                                                   @RequestParam(name = "tenantId", required = false) String tenantId) {
        String oldTenant = TenantContext.getTenant();
        try {
            if (StringUtils.isNotBlank(tenantId)) {
                TenantContext.setTenant(tenantId);
            }
            InspPdbEquip equipment = equipService.getByEquipCode(equipCode);
            if (equipment == null) {
                return Result.error("未找到设备：" + equipCode);
            }
            List<InspPdbRecord> recent = recordService.lambdaQuery()
                    .eq(InspPdbRecord::getEquipId, equipment.getId())
                    .orderByDesc(InspPdbRecord::getInspTime)
                    .last("limit 5")
                    .list();
            //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
            List<InspPdbCheckItem> checkItems = checkItemService.lambdaQuery()
                    .orderByAsc(InspPdbCheckItem::getSortNo)
                    .list();
            boolean overdue = isOverdue(equipment.getNextInspDate());
            Map<String, Object> map = new HashMap<>(8);
            map.put("equipment", equipment);
            map.put("recentRecords", recent);
            map.put("checkItems", checkItems);
            map.put("overdue", overdue);
            //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
            return Result.OK(map);
        } finally {
            if (StringUtils.isNotBlank(oldTenant)) {
                TenantContext.setTenant(oldTenant);
            } else {
                TenantContext.clear();
            }
        }
    }

    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
    @IgnoreAuth
    @Operation(summary = "H5扫码-检查项列表")
    @GetMapping("/checkItems")
    public Result<List<InspPdbCheckItem>> checkItems(@RequestParam(name = "tenantId", required = false) String tenantId) {
        String oldTenant = TenantContext.getTenant();
        try {
            if (StringUtils.isNotBlank(tenantId)) {
                TenantContext.setTenant(tenantId);
            }
            List<InspPdbCheckItem> list = checkItemService.lambdaQuery()
                    .orderByAsc(InspPdbCheckItem::getSortNo)
                    .list();
            return Result.OK(list);
        } finally {
            if (StringUtils.isNotBlank(oldTenant)) {
                TenantContext.setTenant(oldTenant);
            } else {
                TenantContext.clear();
            }
        }
    }

    @IgnoreAuth
    @Operation(summary = "H5扫码-提交巡检")
    @PostMapping("/submit")
    public Result<InspPdbRecord> submit(@RequestBody InspPdbSubmitVO vo,
                                        @RequestParam(name = "tenantId", required = false) String tenantId) {
        String oldTenant = TenantContext.getTenant();
        try {
            String tid = StringUtils.isNotBlank(tenantId) ? tenantId : vo.getTenantId();
            if (StringUtils.isNotBlank(tid)) {
                TenantContext.setTenant(tid);
            }
            String inspector = StringUtils.defaultIfBlank(vo.getInspector(), "扫码巡检");
            InspPdbRecord record = recordService.submitInspection(vo, inspector);
            return Result.OK("巡检提交成功！", record);
        } finally {
            if (StringUtils.isNotBlank(oldTenant)) {
                TenantContext.setTenant(oldTenant);
            } else {
                TenantContext.clear();
            }
        }
    }

    @IgnoreAuth
    @Operation(summary = "H5扫码-更新设备状态")
    @PostMapping("/updateStatus")
    public Result<String> updateStatus(@RequestParam(name = "equipCode") String equipCode,
                                       @RequestParam(name = "status") String status,
                                       @RequestParam(name = "tenantId", required = false) String tenantId) {
        String oldTenant = TenantContext.getTenant();
        try {
            if (StringUtils.isNotBlank(tenantId)) {
                TenantContext.setTenant(tenantId);
            }
            if (!"正常".equals(status) && !"异常".equals(status) && !"停用".equals(status)) {
                return Result.error("状态仅支持：正常/异常/停用");
            }
            InspPdbEquip equipment = equipService.getByEquipCode(equipCode);
            if (equipment == null) {
                return Result.error("未找到设备：" + equipCode);
            }
            equipment.setStatus(status);
            equipService.updateById(equipment);
            return Result.OK("状态已更新");
        } finally {
            if (StringUtils.isNotBlank(oldTenant)) {
                TenantContext.setTenant(oldTenant);
            } else {
                TenantContext.clear();
            }
        }
    }

    private boolean isOverdue(Date nextInspDate) {
        if (nextInspDate == null) {
            return false;
        }
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        Calendar next = Calendar.getInstance();
        next.setTime(nextInspDate);
        next.set(Calendar.HOUR_OF_DAY, 0);
        next.set(Calendar.MINUTE, 0);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        return next.before(today);
    }
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
