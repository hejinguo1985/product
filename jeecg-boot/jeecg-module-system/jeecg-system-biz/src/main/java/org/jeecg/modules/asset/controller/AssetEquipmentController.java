package org.jeecg.modules.asset.controller;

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
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.config.JeecgBaseConfig;
import org.jeecg.modules.asset.entity.AssetCustomer;
import org.jeecg.modules.asset.entity.AssetEquipType;
import org.jeecg.modules.asset.entity.AssetEquipment;
import org.jeecg.modules.asset.entity.AssetProject;
import org.jeecg.modules.asset.service.IAssetCustomerService;
import org.jeecg.modules.asset.service.IAssetEquipTypeService;
import org.jeecg.modules.asset.service.IAssetEquipmentService;
import org.jeecg.modules.asset.service.IAssetProjectService;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 一物一码-设备台账
 */
@Slf4j
@Tag(name = "一物一码-设备台账")
@RestController
@RequestMapping("/asset/equipment")
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备台账CRUD与扫码查询-----------
public class AssetEquipmentController extends JeecgController<AssetEquipment, IAssetEquipmentService> {

    @Autowired
    private IAssetEquipmentService equipmentService;
    @Autowired
    private IAssetEquipTypeService equipTypeService;
    @Autowired
    private IAssetCustomerService customerService;
    @Autowired
    private IAssetProjectService projectService;
    @Autowired
    private JeecgBaseConfig jeecgBaseConfig;

    @Operation(summary = "设备台账-分页列表")
    @PermissionData(pageComponent = "asset/equipment/index")
    @GetMapping("/list")
    public Result<IPage<AssetEquipment>> list(AssetEquipment equipment,
                                              @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                              @RequestParam(name = "pageSize", defaultValue = "12") Integer pageSize,
                                              HttpServletRequest req) {
        QueryWrapper<AssetEquipment> queryWrapper = QueryGenerator.initQueryWrapper(equipment, req.getParameterMap());
        queryWrapper.orderByDesc("create_time");
        return Result.OK(equipmentService.page(new Page<>(pageNo, pageSize), queryWrapper));
    }

    @AutoLog(value = "设备台账-添加")
    @Operation(summary = "设备台账-添加")
    @PostMapping("/add")
    public Result<AssetEquipment> add(@RequestBody AssetEquipment equipment) {
        fillNames(equipment);
        if (StringUtils.isBlank(equipment.getStatus())) {
            equipment.setStatus("正常");
        }
        if (equipment.getCustomerCanViewDrawing() == null) {
            equipment.setCustomerCanViewDrawing(0);
        }
        if (StringUtils.isBlank(equipment.getEquipCode())) {
            equipment.setEquipCode("AS-" + System.currentTimeMillis());
        }
        //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】租户内设备编码唯一-----------
        if (equipmentService.getByEquipCode(equipment.getEquipCode()) != null) {
            return Result.error("设备编码已存在（当前租户）：" + equipment.getEquipCode());
        }
        //update-end---author:hejg ---date:2026-08-12 for：【一物一码】租户内设备编码唯一-----------
        equipmentService.save(equipment);
        return Result.OK("添加成功！", equipment);
    }

    @AutoLog(value = "设备台账-编辑")
    @Operation(summary = "设备台账-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody AssetEquipment equipment) {
        fillNames(equipment);
        //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】编辑时校验编码唯一-----------
        if (StringUtils.isNotBlank(equipment.getEquipCode())) {
            AssetEquipment exists = equipmentService.getByEquipCode(equipment.getEquipCode());
            if (exists != null && !exists.getId().equals(equipment.getId())) {
                return Result.error("设备编码已存在（当前租户）：" + equipment.getEquipCode());
            }
        }
        //update-end---author:hejg ---date:2026-08-12 for：【一物一码】编辑时校验编码唯一-----------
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
    public Result<AssetEquipment> queryById(@RequestParam(name = "id") String id) {
        return Result.OK(equipmentService.getById(id));
    }

    @Operation(summary = "设备台账-按编码查询")
    @GetMapping("/queryByCode")
    public Result<AssetEquipment> queryByCode(@RequestParam(name = "equipCode") String equipCode) {
        AssetEquipment equipment = equipmentService.getByEquipCode(equipCode);
        if (equipment == null) {
            return Result.error("未找到设备：" + equipCode);
        }
        return Result.OK(equipment);
    }

    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备导入导出-----------
    @Operation(summary = "设备台账-导出")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, AssetEquipment equipment) {
        return super.exportXls(request, equipment, AssetEquipment.class, "一物一码设备台账");
    }

    @Operation(summary = "设备台账-下载导入模板")
    @RequestMapping(value = "/exportXlsTemplate")
    public ModelAndView exportXlsTemplate() {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        AssetEquipment sample = new AssetEquipment();
        sample.setEquipCode("AS-示例编码可留空自动生成");
        sample.setEquipName("示例电机");
        sample.setTypeName("三相异步电机");
        sample.setCustomerName("示例客户");
        sample.setProjectName("示例项目");
        sample.setSerialNo("SN001");
        sample.setModelSpec("Y2-160M");
        sample.setLocation("车间A");
        sample.setResponsible("张工");
        sample.setStatus("正常");
        sample.setParamsJson("{\"rated_power\":\"15\",\"rated_voltage\":\"380\"}");
        sample.setCustomerCanViewDrawing(0);
        sample.setRemark("导入前请按当前租户已有型号/客户/项目名称填写；设备编码留空则自动生成");

        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "一物一码设备导入模板");
        mv.addObject(NormalExcelConstants.CLASS, AssetEquipment.class);
        ExportParams exportParams = new ExportParams("一物一码设备台账报表",
                "导出人:" + (sysUser != null ? sysUser.getRealname() : "system"),
                "一物一码设备台账", ExcelType.XSSF);
        if (jeecgBaseConfig != null && jeecgBaseConfig.getPath() != null) {
            exportParams.setImageBasePath(jeecgBaseConfig.getPath().getUpload());
        }
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, Collections.singletonList(sample));
        return mv;
    }

    @AutoLog(value = "设备台账-导入")
    @Operation(summary = "设备台账-导入")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            MultipartFile file = entity.getValue();
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(false);
            try {
                List<AssetEquipment> list = ExcelImportUtil.importExcel(file.getInputStream(), AssetEquipment.class, params);
                if (list == null) {
                    list = new ArrayList<>();
                }
                String msg = equipmentService.importEquipments(list);
                return Result.OK(msg);
            } catch (Exception e) {
                log.error("设备导入失败", e);
                String msg = e.getMessage();
                if (msg != null && msg.contains("Duplicate entry")) {
                    return Result.error("文件导入失败:有重复数据（当前租户编码冲突）！");
                }
                return Result.error("文件导入失败:" + oConvertUtils.getString(msg, e.toString()));
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    log.warn("关闭导入流失败", e);
                }
            }
        }
        return Result.error("文件导入失败！");
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备导入导出-----------

    private void fillNames(AssetEquipment equipment) {
        if (StringUtils.isNotBlank(equipment.getTypeId()) && StringUtils.isBlank(equipment.getTypeName())) {
            AssetEquipType type = equipTypeService.getById(equipment.getTypeId());
            if (type != null) {
                equipment.setTypeName(type.getTypeName());
            }
        }
        if (StringUtils.isNotBlank(equipment.getCustomerId()) && StringUtils.isBlank(equipment.getCustomerName())) {
            AssetCustomer customer = customerService.getById(equipment.getCustomerId());
            if (customer != null) {
                equipment.setCustomerName(customer.getCustomerName());
            }
        }
        if (StringUtils.isNotBlank(equipment.getProjectId()) && StringUtils.isBlank(equipment.getProjectName())) {
            AssetProject project = projectService.getById(equipment.getProjectId());
            if (project != null) {
                equipment.setProjectName(project.getProjectName());
            }
        }
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备台账CRUD与扫码查询-----------
