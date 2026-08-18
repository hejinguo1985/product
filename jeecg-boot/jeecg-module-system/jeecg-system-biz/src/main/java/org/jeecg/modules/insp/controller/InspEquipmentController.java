package org.jeecg.modules.insp.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.insp.entity.InspEquipType;
import org.jeecg.modules.insp.entity.InspEquipment;
import org.jeecg.modules.insp.service.IInspEquipTypeService;
import org.jeecg.modules.insp.service.IInspEquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

/**
 * 巡检设备台账
 */
@Slf4j
@Tag(name = "巡检设备台账")
@RestController
@RequestMapping("/insp/equipment")
public class InspEquipmentController extends JeecgController<InspEquipment, IInspEquipmentService> {

    @Autowired
    private IInspEquipmentService equipmentService;
    @Autowired
    private IInspEquipTypeService equipTypeService;

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】设备台账CRUD与扫码查询-----------
    @Operation(summary = "设备台账-分页列表")
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @PermissionData(pageComponent = "insp/general/index")
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @GetMapping("/list")
    public Result<IPage<InspEquipment>> list(InspEquipment equipment,
                                             @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                             @RequestParam(name = "pageSize", defaultValue = "12") Integer pageSize,
                                             HttpServletRequest req) {
        QueryWrapper<InspEquipment> queryWrapper = QueryGenerator.initQueryWrapper(equipment, req.getParameterMap());
        queryWrapper.orderByDesc("create_time");
        Page<InspEquipment> page = new Page<>(pageNo, pageSize);
        return Result.OK(equipmentService.page(page, queryWrapper));
    }

    @AutoLog(value = "设备台账-添加")
    @Operation(summary = "设备台账-添加")
    @PostMapping("/add")
    public Result<InspEquipment> add(@RequestBody InspEquipment equipment) {
        fillTypeName(equipment);
        if (StringUtils.isBlank(equipment.getStatus())) {
            equipment.setStatus("正常");
        }
        if (StringUtils.isBlank(equipment.getEquipCode())) {
            equipment.setEquipCode("EQ-" + System.currentTimeMillis());
        }
        equipmentService.save(equipment);
        return Result.OK("添加成功！", equipment);
    }

    @AutoLog(value = "设备台账-编辑")
    @Operation(summary = "设备台账-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody InspEquipment equipment) {
        fillTypeName(equipment);
        equipmentService.updateById(equipment);
        return Result.OK("编辑成功!");
    }

    @AutoLog(value = "设备台账-删除")
    @Operation(summary = "设备台账-删除")
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        equipmentService.removeById(id);
        return Result.OK("删除成功!");
    }

    @AutoLog(value = "设备台账-批量删除")
    @Operation(summary = "设备台账-批量删除")
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        equipmentService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    @Operation(summary = "设备台账-通过id查询")
    @GetMapping("/queryById")
    public Result<InspEquipment> queryById(@RequestParam(name = "id") String id) {
        return Result.OK(equipmentService.getById(id));
    }

    @Operation(summary = "设备台账-按编码扫码查询")
    @GetMapping("/queryByCode")
    public Result<InspEquipment> queryByCode(@RequestParam(name = "equipCode") String equipCode) {
        InspEquipment equipment = equipmentService.getByEquipCode(equipCode);
        if (equipment == null) {
            return Result.error("未找到设备：" + equipCode);
        }
        return Result.OK(equipment);
    }

    private void fillTypeName(InspEquipment equipment) {
        if (StringUtils.isNotBlank(equipment.getTypeId()) && StringUtils.isBlank(equipment.getTypeName())) {
            InspEquipType type = equipTypeService.getById(equipment.getTypeId());
            if (type != null) {
                equipment.setTypeName(type.getTypeName());
            }
        }
    }
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】设备台账CRUD与扫码查询-----------
}
