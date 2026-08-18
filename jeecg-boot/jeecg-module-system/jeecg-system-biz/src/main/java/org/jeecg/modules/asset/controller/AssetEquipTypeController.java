package org.jeecg.modules.asset.controller;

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
import org.jeecg.modules.asset.entity.AssetEquipField;
import org.jeecg.modules.asset.entity.AssetEquipType;
import org.jeecg.modules.asset.service.IAssetEquipFieldService;
import org.jeecg.modules.asset.service.IAssetEquipTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 一物一码-产品型号
 */
@Slf4j
@Tag(name = "一物一码-产品型号")
@RestController
@RequestMapping("/asset/equipType")
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】产品型号与参数字段API-----------
public class AssetEquipTypeController extends JeecgController<AssetEquipType, IAssetEquipTypeService> {

    @Autowired
    private IAssetEquipTypeService equipTypeService;
    @Autowired
    private IAssetEquipFieldService equipFieldService;

    @Operation(summary = "产品型号-分页列表")
    @PermissionData(pageComponent = "asset/equipType/index")
    @GetMapping("/list")
    public Result<IPage<AssetEquipType>> list(AssetEquipType equipType,
                                              @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                              @RequestParam(name = "pageSize", defaultValue = "100") Integer pageSize,
                                              HttpServletRequest req) {
        QueryWrapper<AssetEquipType> queryWrapper = QueryGenerator.initQueryWrapper(equipType, req.getParameterMap());
        queryWrapper.orderByAsc("sort_no");
        return Result.OK(equipTypeService.page(new Page<>(pageNo, pageSize), queryWrapper));
    }

    @Operation(summary = "产品型号-全部列表")
    @GetMapping("/all")
    public Result<List<AssetEquipType>> all() {
        return Result.OK(equipTypeService.lambdaQuery().orderByAsc(AssetEquipType::getSortNo).list());
    }

    @AutoLog(value = "产品型号-添加")
    @Operation(summary = "产品型号-添加")
    @PostMapping("/add")
    public Result<AssetEquipType> add(@RequestBody AssetEquipType equipType) {
        if (StringUtils.isBlank(equipType.getTypeCode()) && StringUtils.isNotBlank(equipType.getTypeName())) {
            equipType.setTypeCode("T" + System.currentTimeMillis());
        }
        equipTypeService.save(equipType);
        return Result.OK("添加成功！", equipType);
    }

    @AutoLog(value = "产品型号-编辑")
    @Operation(summary = "产品型号-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody AssetEquipType equipType) {
        equipTypeService.updateById(equipType);
        return Result.OK("编辑成功!");
    }

    @AutoLog(value = "产品型号-删除")
    @Operation(summary = "产品型号-删除")
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        equipTypeService.removeById(id);
        return Result.OK("删除成功!");
    }

    @AutoLog(value = "产品型号-批量删除")
    @Operation(summary = "产品型号-批量删除")
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        equipTypeService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    @Operation(summary = "产品型号-通过id查询")
    @GetMapping("/queryById")
    public Result<AssetEquipType> queryById(@RequestParam(name = "id") String id) {
        return Result.OK(equipTypeService.getById(id));
    }

    @Operation(summary = "型号字段-列表")
    @GetMapping("/fields")
    public Result<List<AssetEquipField>> fields(@RequestParam(name = "typeId") String typeId) {
        return Result.OK(equipFieldService.listByTypeId(typeId));
    }

    @AutoLog(value = "型号字段-添加")
    @Operation(summary = "型号字段-添加")
    @PostMapping("/fields/add")
    public Result<AssetEquipField> addField(@RequestBody AssetEquipField field) {
        if (StringUtils.isBlank(field.getTypeId())) {
            return Result.error("型号ID不能为空");
        }
        if (StringUtils.isBlank(field.getFieldType())) {
            field.setFieldType("text");
        }
        if (field.getScanShow() == null) {
            field.setScanShow(1);
        }
        if (field.getCustomerShow() == null) {
            field.setCustomerShow(1);
        }
        if (field.getRequired() == null) {
            field.setRequired(0);
        }
        equipFieldService.save(field);
        return Result.OK("添加成功！", field);
    }

    @AutoLog(value = "型号字段-编辑")
    @Operation(summary = "型号字段-编辑")
    @RequestMapping(value = "/fields/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> editField(@RequestBody AssetEquipField field) {
        equipFieldService.updateById(field);
        return Result.OK("编辑成功!");
    }

    @AutoLog(value = "型号字段-删除")
    @Operation(summary = "型号字段-删除")
    @DeleteMapping("/fields/delete")
    public Result<String> deleteField(@RequestParam(name = "id") String id) {
        equipFieldService.removeById(id);
        return Result.OK("删除成功!");
    }

    @AutoLog(value = "型号字段-批量删除")
    @Operation(summary = "型号字段-批量删除")
    @DeleteMapping("/fields/deleteBatch")
    public Result<String> deleteFieldBatch(@RequestParam(name = "ids") String ids) {
        equipFieldService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】产品型号与参数字段API-----------
