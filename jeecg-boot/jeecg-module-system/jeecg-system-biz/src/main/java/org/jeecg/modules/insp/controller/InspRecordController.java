package org.jeecg.modules.insp.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.insp.entity.InspRecord;
import org.jeecg.modules.insp.entity.InspRecordItem;
import org.jeecg.modules.insp.service.IInspEquipmentService;
import org.jeecg.modules.insp.service.IInspRecordItemService;
import org.jeecg.modules.insp.service.IInspRecordService;
import org.jeecg.modules.insp.service.IInspRepairService;
import org.jeecg.modules.insp.vo.InspSubmitVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 巡检记录
 */
@Slf4j
@Tag(name = "巡检记录")
@RestController
@RequestMapping("/insp/record")
public class InspRecordController extends JeecgController<InspRecord, IInspRecordService> {

    @Autowired
    private IInspRecordService recordService;
    @Autowired
    private IInspRecordItemService recordItemService;
    @Autowired
    private IInspEquipmentService equipmentService;
    @Autowired
    private IInspRepairService repairService;

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】巡检记录与提交-----------
    @Operation(summary = "巡检记录-分页列表")
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @PermissionData(pageComponent = "insp/general/index")
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @GetMapping("/list")
    public Result<IPage<InspRecord>> list(InspRecord record,
                                          @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                          @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                          HttpServletRequest req) {
        QueryWrapper<InspRecord> queryWrapper = QueryGenerator.initQueryWrapper(record, req.getParameterMap());
        queryWrapper.orderByDesc("insp_time");
        Page<InspRecord> page = new Page<>(pageNo, pageSize);
        return Result.OK(recordService.page(page, queryWrapper));
    }

    @AutoLog(value = "巡检记录-提交巡检")
    @Operation(summary = "巡检记录-提交巡检")
    @PostMapping("/submit")
    public Result<InspRecord> submit(@RequestBody InspSubmitVO vo) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String inspector = user != null ? user.getRealname() : "未知";
        InspRecord record = recordService.submitInspection(vo, inspector);
        return Result.OK("巡检提交成功！", record);
    }

    @Operation(summary = "巡检记录-详情（含明细）")
    @GetMapping("/detail")
    public Result<Map<String, Object>> detail(@RequestParam(name = "id") String id) {
        InspRecord record = recordService.getById(id);
        List<InspRecordItem> items = recordItemService.listByRecordId(id);
        Map<String, Object> map = new HashMap<>(2);
        map.put("record", record);
        map.put("items", items);
        return Result.OK(map);
    }

    @AutoLog(value = "巡检记录-删除")
    @Operation(summary = "巡检记录-删除")
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        recordService.removeById(id);
        recordItemService.lambdaUpdate().eq(InspRecordItem::getRecordId, id).remove();
        return Result.OK("删除成功!");
    }

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】统计看板与导出-----------
    @Operation(summary = "巡检统计看板")
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> map = new HashMap<>(8);
        map.put("equipTotal", equipmentService.count());
        map.put("equipNormal", equipmentService.lambdaQuery().eq(org.jeecg.modules.insp.entity.InspEquipment::getStatus, "正常").count());
        map.put("equipAbnormal", equipmentService.lambdaQuery().eq(org.jeecg.modules.insp.entity.InspEquipment::getStatus, "异常").count());
        map.put("recordTotal", recordService.count());
        map.put("recordAbnormal", recordService.lambdaQuery().eq(InspRecord::getResult, "异常").count());
        map.put("repairPending", repairService.lambdaQuery().eq(org.jeecg.modules.insp.entity.InspRepair::getStatus, "待处理").count());
        map.put("repairDoing", repairService.lambdaQuery().eq(org.jeecg.modules.insp.entity.InspRepair::getStatus, "维修中").count());
        map.put("repairDone", repairService.lambdaQuery().eq(org.jeecg.modules.insp.entity.InspRepair::getStatus, "已完成").count());
        return Result.OK(map);
    }
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】统计看板与导出-----------

    @RequestMapping("/exportXls")
    public org.springframework.web.servlet.ModelAndView exportXls(HttpServletRequest request, InspRecord record) {
        return super.exportXls(request, record, InspRecord.class, "巡检记录");
    }
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】统计看板与导出-----------
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】巡检记录与提交-----------
}
