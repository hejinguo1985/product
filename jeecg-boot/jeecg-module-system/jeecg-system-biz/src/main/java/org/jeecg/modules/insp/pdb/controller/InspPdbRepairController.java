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
import org.jeecg.modules.insp.pdb.entity.InspPdbRepair;
import org.jeecg.modules.insp.pdb.service.IInspPdbRepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;

/**
 * 配电箱异常维修工单
 */
@Slf4j
@Tag(name = "配电箱异常维修工单")
@RestController
@RequestMapping("/insp/pdb/repair")
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public class InspPdbRepairController extends JeecgController<InspPdbRepair, IInspPdbRepairService> {

    @Autowired
    private IInspPdbRepairService repairService;

    @Operation(summary = "配电箱维修工单-分页列表")
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @PermissionData(pageComponent = "insp/pdb/index")
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @GetMapping("/list")
    public Result<IPage<InspPdbRepair>> list(InspPdbRepair repair,
                                             @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                             @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                             HttpServletRequest req) {
        QueryWrapper<InspPdbRepair> queryWrapper = QueryGenerator.initQueryWrapper(repair, req.getParameterMap());
        queryWrapper.orderByDesc("report_time");
        return Result.OK(repairService.page(new Page<>(pageNo, pageSize), queryWrapper));
    }

    @AutoLog(value = "配电箱维修工单-更新进度")
    @Operation(summary = "配电箱维修工单-更新进度")
    @PostMapping("/updateProgress")
    public Result<String> updateProgress(@RequestBody InspPdbRepair body) {
        //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String defaultHandler = user != null ? user.getRealname() : null;
        repairService.updateProgress(body, defaultHandler);
        return Result.OK("进度已更新");
        //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
    }

    @AutoLog(value = "配电箱维修工单-删除")
    @Operation(summary = "配电箱维修工单-删除")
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
    public ModelAndView exportXls(HttpServletRequest request, InspPdbRepair repair) {
        return super.exportXls(request, repair, InspPdbRepair.class, "配电箱异常维修工单");
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
