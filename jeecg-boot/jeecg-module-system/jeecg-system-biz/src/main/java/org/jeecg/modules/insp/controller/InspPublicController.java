package org.jeecg.modules.insp.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.config.TenantContext;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.modules.insp.entity.InspCheckItem;
import org.jeecg.modules.insp.entity.InspEquipment;
import org.jeecg.modules.insp.entity.InspRecord;
import org.jeecg.modules.insp.service.IInspCheckItemService;
import org.jeecg.modules.insp.service.IInspEquipmentService;
import org.jeecg.modules.insp.service.IInspRecordService;
import org.jeecg.modules.insp.vo.InspSubmitVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 巡检公开接口（微信扫码 H5）
 */
@Slf4j
@Tag(name = "巡检公开接口")
@RestController
@RequestMapping("/insp/public")
public class InspPublicController {

    @Autowired
    private IInspEquipmentService equipmentService;
    @Autowired
    private IInspRecordService recordService;
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】通用H5扫码提交-----------
    @Autowired
    private IInspCheckItemService checkItemService;
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】通用H5扫码提交-----------

    //update-begin---author:hejg ---date:2026-08-11 for：【设备巡检】H5扫码公开档案-----------
    @IgnoreAuth
    @Operation(summary = "H5扫码-设备档案")
    @GetMapping("/equipDetail")
    public Result<Map<String, Object>> equipDetail(@RequestParam(name = "equipCode") String equipCode,
                                                   @RequestParam(name = "tenantId", required = false) String tenantId) {
        String oldTenant = TenantContext.getTenant();
        try {
            if (StringUtils.isNotBlank(tenantId)) {
                TenantContext.setTenant(tenantId);
            }
            InspEquipment equipment = equipmentService.getByEquipCode(equipCode);
            if (equipment == null) {
                return Result.error("未找到设备：" + equipCode);
            }
            List<InspRecord> recent = recordService.lambdaQuery()
                    .eq(InspRecord::getEquipId, equipment.getId())
                    .orderByDesc(InspRecord::getInspTime)
                    .last("limit 5")
                    .list();
            //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】通用H5扫码提交-----------
            List<InspCheckItem> checkItems = Collections.emptyList();
            if (StringUtils.isNotBlank(equipment.getTypeId())) {
                checkItems = checkItemService.listByTypeId(equipment.getTypeId());
            }
            Map<String, Object> map = new HashMap<>(8);
            map.put("equipment", equipment);
            map.put("recentRecords", recent);
            map.put("checkItems", checkItems);
            //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】通用H5扫码提交-----------
            return Result.OK(map);
        } finally {
            if (StringUtils.isNotBlank(oldTenant)) {
                TenantContext.setTenant(oldTenant);
            } else {
                TenantContext.clear();
            }
        }
    }
    //update-end---author:hejg ---date:2026-08-11 for：【设备巡检】H5扫码公开档案-----------

    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】通用H5扫码提交-----------
    @IgnoreAuth
    @Operation(summary = "H5扫码-检查项列表")
    @GetMapping("/checkItems")
    public Result<List<InspCheckItem>> checkItems(@RequestParam(name = "typeId") String typeId,
                                                  @RequestParam(name = "tenantId", required = false) String tenantId) {
        String oldTenant = TenantContext.getTenant();
        try {
            if (StringUtils.isNotBlank(tenantId)) {
                TenantContext.setTenant(tenantId);
            }
            return Result.OK(checkItemService.listByTypeId(typeId));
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
    public Result<InspRecord> submit(@RequestBody InspSubmitVO vo,
                                     @RequestParam(name = "tenantId", required = false) String tenantId) {
        String oldTenant = TenantContext.getTenant();
        try {
            String tid = StringUtils.isNotBlank(tenantId) ? tenantId : vo.getTenantId();
            if (StringUtils.isNotBlank(tid)) {
                TenantContext.setTenant(tid);
            }
            String inspector = StringUtils.defaultIfBlank(vo.getInspector(), "扫码巡检");
            InspRecord record = recordService.submitInspection(vo, inspector);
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
            InspEquipment equipment = equipmentService.getByEquipCode(equipCode);
            if (equipment == null) {
                return Result.error("未找到设备：" + equipCode);
            }
            equipment.setStatus(status);
            equipmentService.updateById(equipment);
            return Result.OK("状态已更新");
        } finally {
            if (StringUtils.isNotBlank(oldTenant)) {
                TenantContext.setTenant(oldTenant);
            } else {
                TenantContext.clear();
            }
        }
    }
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】通用H5扫码提交-----------
}
