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
import org.jeecg.modules.asset.entity.AssetServiceRecord;
import org.jeecg.modules.asset.service.IAssetEquipmentService;
import org.jeecg.modules.asset.service.IAssetServiceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 一物一码-现场服务记录
 */
@Slf4j
@Tag(name = "一物一码-现场服务")
@RestController
@RequestMapping("/asset/service")
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】现场服务记录API-----------
public class AssetServiceController extends JeecgController<AssetServiceRecord, IAssetServiceRecordService> {

    @Autowired
    private IAssetServiceRecordService serviceRecordService;
    @Autowired
    private IAssetEquipmentService equipmentService;

    //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】现场服务分页列表-----------
    @Operation(summary = "现场服务-分页列表")
    @PermissionData(pageComponent = "asset/service/index")
    @GetMapping("/list")
    public Result<IPage<AssetServiceRecord>> list(AssetServiceRecord record,
                                                  @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                  @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                  HttpServletRequest req) {
        QueryWrapper<AssetServiceRecord> queryWrapper = QueryGenerator.initQueryWrapper(record, req.getParameterMap());
        queryWrapper.orderByDesc("service_time");
        return Result.OK(serviceRecordService.page(new Page<>(pageNo, pageSize), queryWrapper));
    }
    //update-end---author:hejg ---date:2026-08-17 for：【一物一码】现场服务分页列表-----------

    @Operation(summary = "现场服务-按设备查询")
    @GetMapping("/listByEquip")
    public Result<List<AssetServiceRecord>> listByEquip(@RequestParam(name = "equipId") String equipId) {
        return Result.OK(serviceRecordService.listByEquipId(equipId));
    }

    @AutoLog(value = "现场服务-添加")
    @Operation(summary = "现场服务-添加")
    @PostMapping("/add")
    public Result<AssetServiceRecord> add(@RequestBody AssetServiceRecord record) {
        if (StringUtils.isBlank(record.getEquipId())) {
            return Result.error("设备ID不能为空");
        }
        AssetEquipment equipment = equipmentService.getById(record.getEquipId());
        if (equipment == null) {
            return Result.error("设备不存在");
        }
        if (StringUtils.isBlank(record.getEquipCode())) {
            record.setEquipCode(equipment.getEquipCode());
        }
        if (StringUtils.isBlank(record.getEquipName())) {
            record.setEquipName(equipment.getEquipName());
        }
        if (StringUtils.isBlank(record.getServiceType())) {
            record.setServiceType("现场检查");
        }
        if (StringUtils.isBlank(record.getResult())) {
            record.setResult("正常");
        }
        if (record.getServiceTime() == null) {
            record.setServiceTime(new Date());
        }
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (user != null) {
            if (StringUtils.isBlank(record.getEngineer())) {
                record.setEngineer(user.getRealname());
            }
            if (StringUtils.isBlank(record.getEngineerUsername())) {
                record.setEngineerUsername(user.getUsername());
            }
        }
        serviceRecordService.save(record);
        equipment.setLastServiceTime(record.getServiceTime());
        if ("异常".equals(record.getResult()) && !"停用".equals(equipment.getStatus())) {
            equipment.setStatus("异常");
        } else if ("正常".equals(record.getResult()) && !"停用".equals(equipment.getStatus())) {
            equipment.setStatus("正常");
        }
        equipmentService.updateById(equipment);
        return Result.OK("添加成功！", record);
    }

    @Operation(summary = "现场服务-通过id查询")
    @GetMapping("/queryById")
    public Result<AssetServiceRecord> queryById(@RequestParam(name = "id") String id) {
        return Result.OK(serviceRecordService.getById(id));
    }

    @AutoLog(value = "现场服务-删除")
    @Operation(summary = "现场服务-删除")
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        serviceRecordService.removeById(id);
        return Result.OK("删除成功!");
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】现场服务记录API-----------
