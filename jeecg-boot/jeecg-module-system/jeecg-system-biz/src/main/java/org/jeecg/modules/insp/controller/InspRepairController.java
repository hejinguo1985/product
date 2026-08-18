package org.jeecg.modules.insp.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.insp.entity.InspEquipment;
import org.jeecg.modules.insp.entity.InspRepair;
import org.jeecg.modules.insp.notify.InspNotifyService;
import org.jeecg.modules.insp.service.IInspEquipmentService;
import org.jeecg.modules.insp.service.IInspRepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
import java.util.Date;

/**
 * 异常维修工单
 */
@Slf4j
@Tag(name = "异常维修工单")
@RestController
@RequestMapping("/insp/repair")
public class InspRepairController extends JeecgController<InspRepair, IInspRepairService> {

    @Autowired
    private IInspRepairService repairService;
    @Autowired
    private IInspEquipmentService equipmentService;
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
    @Autowired
    private InspNotifyService notifyService;
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】维修工单CRUD与进度更新-----------
    @Operation(summary = "维修工单-分页列表")
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @PermissionData(pageComponent = "insp/general/index")
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @GetMapping("/list")
    public Result<IPage<InspRepair>> list(InspRepair repair,
                                          @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                          @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                          HttpServletRequest req) {
        QueryWrapper<InspRepair> queryWrapper = QueryGenerator.initQueryWrapper(repair, req.getParameterMap());
        queryWrapper.orderByDesc("report_time");
        return Result.OK(repairService.page(new Page<>(pageNo, pageSize), queryWrapper));
    }

    @AutoLog(value = "维修工单-更新进度")
    @Operation(summary = "维修工单-更新进度")
    @PostMapping("/updateProgress")
    public Result<String> updateProgress(@RequestBody InspRepair body) {
        if (StringUtils.isBlank(body.getId())) {
            return Result.error("工单ID不能为空");
        }
        InspRepair db = repairService.getById(body.getId());
        if (db == null) {
            return Result.error("工单不存在");
        }
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isNotBlank(body.getStatus())) {
            db.setStatus(body.getStatus());
            if ("已完成".equals(body.getStatus())) {
                db.setFinishTime(new Date());
            } else {
                db.setFinishTime(null);
            }
        }
        if (StringUtils.isNotBlank(body.getHandleRemark())) {
            db.setHandleRemark(body.getHandleRemark());
        }
        if (StringUtils.isNotBlank(body.getHandler())) {
            db.setHandler(body.getHandler());
        } else if (user != null && StringUtils.isBlank(db.getHandler())) {
            db.setHandler(user.getRealname());
        }
        repairService.updateById(db);
        //update-begin---author:hejg ---date:2026-08-11 for：【设备巡检】维修完成回写设备状态-----------
        if ("已完成".equals(db.getStatus()) && StringUtils.isNotBlank(db.getEquipId())) {
            long openCount = repairService.lambdaQuery()
                    .eq(InspRepair::getEquipId, db.getEquipId())
                    .in(InspRepair::getStatus, Arrays.asList("待处理", "维修中"))
                    .count();
            if (openCount == 0) {
                InspEquipment equipment = equipmentService.getById(db.getEquipId());
                if (equipment != null && !"停用".equals(equipment.getStatus())) {
                    equipment.setStatus("正常");
                    equipmentService.updateById(equipment);
                }
            }
        }
        //update-end---author:hejg ---date:2026-08-11 for：【设备巡检】维修完成回写设备状态-----------
        //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
        InspEquipment equipForNotify = StringUtils.isNotBlank(db.getEquipId())
                ? equipmentService.getById(db.getEquipId()) : null;
        notifyService.notifyRepairProgress(
                InspNotifyService.MODULE_GENERAL,
                db.getEquipName(),
                db.getEquipCode(),
                db.getStatus(),
                db.getHandler(),
                db.getHandleRemark(),
                equipForNotify != null ? equipForNotify.getResponsible() : null,
                db.getReporter(),
                db.getHandler()
        );
        //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
        return Result.OK("进度已更新");
    }

    @AutoLog(value = "维修工单-删除")
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        repairService.removeById(id);
        return Result.OK("删除成功!");
    }

    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        repairService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    @RequestMapping("/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspRepair repair) {
        return super.exportXls(request, repair, InspRepair.class, "异常维修工单");
    }
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】维修工单CRUD与进度更新-----------
}
