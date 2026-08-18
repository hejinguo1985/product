package org.jeecg.modules.asset.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.asset.entity.AssetEquipment;
import org.jeecg.modules.asset.entity.AssetFault;
import org.jeecg.modules.asset.notify.AssetNotifyService;
import org.jeecg.modules.asset.service.IAssetEquipmentService;
import org.jeecg.modules.asset.service.IAssetFaultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 一物一码-故障工单
 */
@Slf4j
@Tag(name = "一物一码-故障工单")
@RestController
@RequestMapping("/asset/fault")
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】故障工单CRUD与处理-----------
public class AssetFaultController extends JeecgController<AssetFault, IAssetFaultService> {

    @Autowired
    private IAssetFaultService faultService;
    @Autowired
    private IAssetEquipmentService equipmentService;
    @Autowired
    private AssetNotifyService notifyService;

    @Operation(summary = "故障工单-分页列表")
    @PermissionData(pageComponent = "asset/fault/index")
    @GetMapping("/list")
    public Result<IPage<AssetFault>> list(AssetFault fault,
                                          @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                          @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                          HttpServletRequest req) {
        QueryWrapper<AssetFault> queryWrapper = QueryGenerator.initQueryWrapper(fault, req.getParameterMap());
        queryWrapper.orderByDesc("report_time");
        return Result.OK(faultService.page(new Page<>(pageNo, pageSize), queryWrapper));
    }

    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】按设备查故障工单-----------
    @Operation(summary = "故障工单-按设备查询")
    @GetMapping("/listByEquip")
    public Result<List<AssetFault>> listByEquip(@RequestParam(name = "equipId") String equipId) {
        return Result.OK(faultService.listByEquipId(equipId));
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】按设备查故障工单-----------

    @AutoLog(value = "故障工单-添加")
    @Operation(summary = "故障工单-添加")
    @PostMapping("/add")
    public Result<AssetFault> add(@RequestBody AssetFault fault) {
        fillEquipInfo(fault);
        if (StringUtils.isBlank(fault.getStatus())) {
            fault.setStatus("待处理");
        }
        if (fault.getReportTime() == null) {
            fault.setReportTime(new Date());
        }
        //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】PC新增工单号-----------
        if (StringUtils.isBlank(fault.getFaultNo())) {
            fault.setFaultNo(faultService.nextFaultNo());
        }
        //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】PC新增工单号-----------
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (user != null) {
            if (StringUtils.isBlank(fault.getReporter())) {
                fault.setReporter(user.getRealname());
            }
            if (StringUtils.isBlank(fault.getReporterUsername())) {
                fault.setReporterUsername(user.getUsername());
            }
        }
        faultService.save(fault);
        AssetEquipment equipment = StringUtils.isNotBlank(fault.getEquipId())
                ? equipmentService.getById(fault.getEquipId()) : null;
        notifyService.notifyFaultReport(
                fault.getEquipName(),
                fault.getEquipCode(),
                fault.getFaultType(),
                fault.getReporter(),
                fault.getDescription(),
                equipment != null ? equipment.getResponsible() : null,
                "admin"
        );
        if (equipment != null && !"停用".equals(equipment.getStatus())) {
            equipment.setStatus("异常");
            equipmentService.updateById(equipment);
        }
        return Result.OK("添加成功！", fault);
    }

    @AutoLog(value = "故障工单-编辑")
    @Operation(summary = "故障工单-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody AssetFault fault) {
        faultService.updateById(fault);
        return Result.OK("编辑成功!");
    }

    @AutoLog(value = "故障工单-处理")
    @Operation(summary = "故障工单-处理(更新状态)")
    @PostMapping("/handle")
    public Result<String> handle(@RequestBody AssetFault body) {
        if (StringUtils.isBlank(body.getId())) {
            return Result.error("工单ID不能为空");
        }
        AssetFault db = faultService.getById(body.getId());
        if (db == null) {
            return Result.error("工单不存在");
        }
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isNotBlank(body.getStatus())) {
            db.setStatus(body.getStatus());
            //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】受理/完成时间-----------
            if ("已受理".equals(body.getStatus()) && db.getAcceptTime() == null) {
                db.setAcceptTime(new Date());
            }
            if ("已完成".equals(body.getStatus())) {
                db.setFinishTime(new Date());
            } else {
                db.setFinishTime(null);
            }
            //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】受理/完成时间-----------
        }
        if (StringUtils.isNotBlank(body.getHandleRemark())) {
            db.setHandleRemark(body.getHandleRemark());
        }
        if (StringUtils.isNotBlank(body.getHandlePhotos())) {
            db.setHandlePhotos(body.getHandlePhotos());
        }
        //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】指派工程师-----------
        if (StringUtils.isNotBlank(body.getAssignee())) {
            db.setAssignee(body.getAssignee());
        }
        if (StringUtils.isNotBlank(body.getAssigneeUsername())) {
            db.setAssigneeUsername(body.getAssigneeUsername());
        }
        //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】指派工程师-----------
        if (StringUtils.isNotBlank(body.getHandler())) {
            db.setHandler(body.getHandler());
        } else if (user != null && StringUtils.isBlank(db.getHandler())) {
            db.setHandler(user.getRealname());
        }
        faultService.updateById(db);

        //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】完成/重新激活同步设备状态-----------
        if (StringUtils.isNotBlank(db.getEquipId())) {
            if ("已完成".equals(db.getStatus())) {
                long openCount = faultService.lambdaQuery()
                        .eq(AssetFault::getEquipId, db.getEquipId())
                        .in(AssetFault::getStatus, Arrays.asList("待处理", "已受理", "处理中"))
                        .count();
                if (openCount == 0) {
                    AssetEquipment equipment = equipmentService.getById(db.getEquipId());
                    if (equipment != null && !"停用".equals(equipment.getStatus())) {
                        equipment.setStatus("正常");
                        equipmentService.updateById(equipment);
                    }
                }
            } else if ("待处理".equals(db.getStatus()) || "已受理".equals(db.getStatus()) || "处理中".equals(db.getStatus())) {
                // PC 重新激活：设备恢复异常
                AssetEquipment equipment = equipmentService.getById(db.getEquipId());
                if (equipment != null && !"停用".equals(equipment.getStatus())) {
                    equipment.setStatus("异常");
                    equipmentService.updateById(equipment);
                }
            }
        }
        //update-end---author:hejg ---date:2026-08-12 for：【一物一码】完成/重新激活同步设备状态-----------

        notifyService.notifyFaultProgress(
                db.getEquipName(),
                db.getEquipCode(),
                db.getStatus(),
                StringUtils.isNotBlank(db.getAssignee()) ? db.getAssignee() : db.getHandler(),
                db.getHandleRemark(),
                db.getReporterUsername()
        );
        return Result.OK("处理成功");
    }

    //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】H5申报人评价接口-----------
    @AutoLog(value = "故障工单-评价")
    @Operation(summary = "故障工单-申报人评价")
    @PostMapping("/rate")
    public Result<String> rate(@RequestBody AssetFault body) {
        if (StringUtils.isBlank(body.getId())) {
            return Result.error("工单ID不能为空");
        }
        if (body.getRating() == null || body.getRating() < 1 || body.getRating() > 5) {
            return Result.error("请选择1-5星评价");
        }
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (user == null) {
            return Result.error("请先登录");
        }
        AssetFault db = faultService.getById(body.getId());
        if (db == null) {
            return Result.error("工单不存在");
        }
        if (!"已完成".equals(db.getStatus())) {
            return Result.error("仅已完成工单可评价");
        }
        if (StringUtils.isBlank(db.getReporterUsername()) || !db.getReporterUsername().equals(user.getUsername())) {
            return Result.error("仅申报人可评价");
        }
        if (db.getRating() != null) {
            return Result.error("该工单已评价");
        }
        db.setRating(body.getRating());
        db.setRatingRemark(body.getRatingRemark());
        db.setRatingTime(new Date());
        faultService.updateById(db);
        return Result.OK("评价成功");
    }
    //update-end---author:hejg ---date:2026-08-17 for：【一物一码】H5申报人评价接口-----------

    @AutoLog(value = "故障工单-删除")
    @Operation(summary = "故障工单-删除")
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        faultService.removeById(id);
        return Result.OK("删除成功!");
    }

    @AutoLog(value = "故障工单-批量删除")
    @Operation(summary = "故障工单-批量删除")
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        faultService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    @Operation(summary = "故障工单-通过id查询")
    @GetMapping("/queryById")
    public Result<AssetFault> queryById(@RequestParam(name = "id") String id) {
        return Result.OK(faultService.getById(id));
    }

    private void fillEquipInfo(AssetFault fault) {
        if (StringUtils.isBlank(fault.getEquipId())) {
            return;
        }
        AssetEquipment equipment = equipmentService.getById(fault.getEquipId());
        if (equipment == null) {
            return;
        }
        if (StringUtils.isBlank(fault.getEquipCode())) {
            fault.setEquipCode(equipment.getEquipCode());
        }
        if (StringUtils.isBlank(fault.getEquipName())) {
            fault.setEquipName(equipment.getEquipName());
        }
        if (StringUtils.isBlank(fault.getCustomerId())) {
            fault.setCustomerId(equipment.getCustomerId());
        }
        //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】位置快照-----------
        if (StringUtils.isBlank(fault.getEquipLocation())) {
            fault.setEquipLocation(equipment.getLocation());
        }
        //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】位置快照-----------
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】故障工单CRUD与处理-----------
