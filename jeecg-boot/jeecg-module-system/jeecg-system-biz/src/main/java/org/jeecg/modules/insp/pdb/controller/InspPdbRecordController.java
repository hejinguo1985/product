package org.jeecg.modules.insp.pdb.controller;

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
import org.jeecg.modules.insp.pdb.entity.InspPdbEquip;
import org.jeecg.modules.insp.pdb.entity.InspPdbRecord;
import org.jeecg.modules.insp.pdb.entity.InspPdbRecordItem;
import org.jeecg.modules.insp.pdb.entity.InspPdbRepair;
import org.jeecg.modules.insp.pdb.service.IInspPdbEquipService;
import org.jeecg.modules.insp.pdb.service.IInspPdbRecordItemService;
import org.jeecg.modules.insp.pdb.service.IInspPdbRecordService;
import org.jeecg.modules.insp.pdb.service.IInspPdbRepairService;
import org.jeecg.modules.insp.pdb.vo.InspPdbSubmitVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 配电箱巡检记录
 */
@Slf4j
@Tag(name = "配电箱巡检记录")
@RestController
@RequestMapping("/insp/pdb/record")
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public class InspPdbRecordController extends JeecgController<InspPdbRecord, IInspPdbRecordService> {

    @Autowired
    private IInspPdbRecordService recordService;
    @Autowired
    private IInspPdbRecordItemService recordItemService;
    @Autowired
    private IInspPdbEquipService equipService;
    @Autowired
    private IInspPdbRepairService repairService;

    @Operation(summary = "配电箱巡检记录-分页列表")
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @PermissionData(pageComponent = "insp/pdb/index")
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @GetMapping("/list")
    public Result<IPage<InspPdbRecord>> list(InspPdbRecord record,
                                             @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                             @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                             HttpServletRequest req) {
        QueryWrapper<InspPdbRecord> queryWrapper = QueryGenerator.initQueryWrapper(record, req.getParameterMap());
        queryWrapper.orderByDesc("insp_time");
        Page<InspPdbRecord> page = new Page<>(pageNo, pageSize);
        return Result.OK(recordService.page(page, queryWrapper));
    }

    @AutoLog(value = "配电箱巡检记录-提交巡检")
    @Operation(summary = "配电箱巡检记录-提交巡检")
    @PostMapping("/submit")
    public Result<InspPdbRecord> submit(@RequestBody InspPdbSubmitVO vo) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String inspector = user != null ? user.getRealname() : "未知";
        InspPdbRecord record = recordService.submitInspection(vo, inspector);
        return Result.OK("巡检提交成功！", record);
    }

    @Operation(summary = "配电箱巡检记录-详情（含明细）")
    @GetMapping("/detail")
    public Result<Map<String, Object>> detail(@RequestParam(name = "id") String id) {
        InspPdbRecord record = recordService.getById(id);
        List<InspPdbRecordItem> items = recordItemService.listByRecordId(id);
        Map<String, Object> map = new HashMap<>(2);
        map.put("record", record);
        map.put("items", items);
        return Result.OK(map);
    }

    @AutoLog(value = "配电箱巡检记录-删除")
    @Operation(summary = "配电箱巡检记录-删除")
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        recordService.removeById(id);
        recordItemService.lambdaUpdate().eq(InspPdbRecordItem::getRecordId, id).remove();
        return Result.OK("删除成功!");
    }

    @Operation(summary = "配电箱巡检统计看板")
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> map = new HashMap<>(16);
        long equipTotal = equipService.count();
        long equipNormal = equipService.lambdaQuery().eq(InspPdbEquip::getStatus, "正常").count();
        long equipAbnormal = equipService.lambdaQuery().eq(InspPdbEquip::getStatus, "异常").count();
        long recordTotal = recordService.count();
        long recordAbnormal = recordService.lambdaQuery().eq(InspPdbRecord::getResult, "异常").count();
        long repairPending = repairService.lambdaQuery().eq(InspPdbRepair::getStatus, "待处理").count();
        long repairDoing = repairService.lambdaQuery().eq(InspPdbRepair::getStatus, "维修中").count();
        long repairDone = repairService.lambdaQuery().eq(InspPdbRepair::getStatus, "已完成").count();
        //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        long dueSoon = equipService.lambdaQuery()
                .ne(InspPdbEquip::getStatus, "停用")
                .isNotNull(InspPdbEquip::getNextInspDate)
                .apply("next_insp_date >= CURDATE() AND next_insp_date <= DATE_ADD(CURDATE(), INTERVAL IFNULL(remind_days_before, 3) DAY)")
                .count();
        long overdue = equipService.lambdaQuery()
                .ne(InspPdbEquip::getStatus, "停用")
                .isNotNull(InspPdbEquip::getNextInspDate)
                .apply("next_insp_date < CURDATE()")
                .count();
        long repairAccept = repairService.lambdaQuery().eq(InspPdbRepair::getStatus, "待验收").count();
        //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        map.put("equipTotal", equipTotal);
        map.put("equipNormal", equipNormal);
        map.put("equipAbnormal", equipAbnormal);
        map.put("recordTotal", recordTotal);
        map.put("recordAbnormal", recordAbnormal);
        map.put("repairPending", repairPending);
        map.put("repairDoing", repairDoing);
        map.put("repairDone", repairDone);
        //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        map.put("dueSoon", dueSoon);
        map.put("overdue", overdue);
        map.put("repairAccept", repairAccept);
        //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        return Result.OK(map);
    }

    @RequestMapping("/exportXls")
    public org.springframework.web.servlet.ModelAndView exportXls(HttpServletRequest request, InspPdbRecord record) {
        return super.exportXls(request, record, InspPdbRecord.class, "配电箱巡检记录");
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
