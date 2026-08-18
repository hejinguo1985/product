package org.jeecg.modules.insp.pdb.controller;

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
import org.jeecg.modules.insp.pdb.entity.InspPdbEquip;
import org.jeecg.modules.insp.pdb.service.IInspPdbEquipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

/**
 * 配电箱设备台账
 */
@Slf4j
@Tag(name = "配电箱设备台账")
@RestController
@RequestMapping("/insp/pdb/equip")
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public class InspPdbEquipController extends JeecgController<InspPdbEquip, IInspPdbEquipService> {

    @Autowired
    private IInspPdbEquipService equipService;

    @Operation(summary = "配电箱台账-分页列表")
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @PermissionData(pageComponent = "insp/pdb/index")
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】本部门及以下数据权限-----------
    @GetMapping("/list")
    public Result<IPage<InspPdbEquip>> list(InspPdbEquip equip,
                                            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                            @RequestParam(name = "pageSize", defaultValue = "12") Integer pageSize,
                                            HttpServletRequest req) {
        QueryWrapper<InspPdbEquip> queryWrapper = QueryGenerator.initQueryWrapper(equip, req.getParameterMap());
        queryWrapper.orderByDesc("create_time");
        Page<InspPdbEquip> page = new Page<>(pageNo, pageSize);
        return Result.OK(equipService.page(page, queryWrapper));
    }

    @AutoLog(value = "配电箱台账-添加")
    @Operation(summary = "配电箱台账-添加")
    @PostMapping("/add")
    public Result<InspPdbEquip> add(@RequestBody InspPdbEquip equip) {
        if (StringUtils.isBlank(equip.getStatus())) {
            equip.setStatus("正常");
        }
        if (StringUtils.isBlank(equip.getEquipCode())) {
            equip.setEquipCode("PDB-" + System.currentTimeMillis());
        }
        equipService.save(equip);
        return Result.OK("添加成功！", equip);
    }

    @AutoLog(value = "配电箱台账-编辑")
    @Operation(summary = "配电箱台账-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody InspPdbEquip equip) {
        equipService.updateById(equip);
        return Result.OK("编辑成功!");
    }

    @AutoLog(value = "配电箱台账-删除")
    @Operation(summary = "配电箱台账-删除")
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        equipService.removeById(id);
        return Result.OK("删除成功!");
    }

    @AutoLog(value = "配电箱台账-批量删除")
    @Operation(summary = "配电箱台账-批量删除")
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        equipService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    @Operation(summary = "配电箱台账-通过id查询")
    @GetMapping("/queryById")
    public Result<InspPdbEquip> queryById(@RequestParam(name = "id") String id) {
        return Result.OK(equipService.getById(id));
    }

    @Operation(summary = "配电箱台账-按编码扫码查询")
    @GetMapping("/queryByCode")
    public Result<InspPdbEquip> queryByCode(@RequestParam(name = "equipCode") String equipCode) {
        InspPdbEquip equip = equipService.getByEquipCode(equipCode);
        if (equip == null) {
            return Result.error("未找到设备：" + equipCode);
        }
        return Result.OK(equip);
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
