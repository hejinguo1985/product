package org.jeecg.modules.insp.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.insp.entity.InspEquipType;
import org.jeecg.modules.insp.service.IInspEquipTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 巡检设备类型
 */
@Slf4j
@Tag(name = "巡检设备类型")
@RestController
@RequestMapping("/insp/equipType")
public class InspEquipTypeController extends JeecgController<InspEquipType, IInspEquipTypeService> {

    @Autowired
    private IInspEquipTypeService equipTypeService;

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】设备类型CRUD-----------
    @Operation(summary = "设备类型-分页列表")
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @PermissionData(pageComponent = "insp/general/index")
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @GetMapping("/list")
    public Result<IPage<InspEquipType>> list(InspEquipType equipType,
                                             @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                             @RequestParam(name = "pageSize", defaultValue = "100") Integer pageSize,
                                             HttpServletRequest req) {
        QueryWrapper<InspEquipType> queryWrapper = QueryGenerator.initQueryWrapper(equipType, req.getParameterMap());
        queryWrapper.orderByAsc("sort_no");
        Page<InspEquipType> page = new Page<>(pageNo, pageSize);
        return Result.OK(equipTypeService.page(page, queryWrapper));
    }

    @Operation(summary = "设备类型-全部列表")
    @GetMapping("/all")
    public Result<List<InspEquipType>> all() {
        return Result.OK(equipTypeService.lambdaQuery().orderByAsc(InspEquipType::getSortNo).list());
    }

    @AutoLog(value = "设备类型-添加")
    @Operation(summary = "设备类型-添加")
    @PostMapping("/add")
    public Result<String> add(@RequestBody InspEquipType equipType) {
        if (org.apache.commons.lang3.StringUtils.isBlank(equipType.getTypeCode())
                && org.apache.commons.lang3.StringUtils.isNotBlank(equipType.getTypeName())) {
            equipType.setTypeCode("T" + System.currentTimeMillis());
        }
        equipTypeService.save(equipType);
        return Result.OK("添加成功！");
    }

    @AutoLog(value = "设备类型-编辑")
    @Operation(summary = "设备类型-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody InspEquipType equipType) {
        equipTypeService.updateById(equipType);
        return Result.OK("编辑成功!");
    }

    @AutoLog(value = "设备类型-删除")
    @Operation(summary = "设备类型-删除")
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        equipTypeService.removeById(id);
        return Result.OK("删除成功!");
    }

    @AutoLog(value = "设备类型-批量删除")
    @Operation(summary = "设备类型-批量删除")
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        equipTypeService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    @Operation(summary = "设备类型-通过id查询")
    @GetMapping("/queryById")
    public Result<InspEquipType> queryById(@RequestParam(name = "id") String id) {
        return Result.OK(equipTypeService.getById(id));
    }
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】设备类型CRUD-----------
}
