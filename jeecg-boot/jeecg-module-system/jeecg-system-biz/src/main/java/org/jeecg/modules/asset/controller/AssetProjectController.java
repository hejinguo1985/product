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
import org.jeecg.modules.asset.entity.AssetProject;
import org.jeecg.modules.asset.service.IAssetProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 一物一码-项目管理
 */
@Slf4j
@Tag(name = "一物一码-项目")
@RestController
@RequestMapping("/asset/project")
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】项目CRUD与按客户查询-----------
public class AssetProjectController extends JeecgController<AssetProject, IAssetProjectService> {

    @Autowired
    private IAssetProjectService projectService;

    @Operation(summary = "项目-分页列表")
    @PermissionData(pageComponent = "asset/project/index")
    @GetMapping("/list")
    public Result<IPage<AssetProject>> list(AssetProject project,
                                            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                            HttpServletRequest req) {
        QueryWrapper<AssetProject> queryWrapper = QueryGenerator.initQueryWrapper(project, req.getParameterMap());
        queryWrapper.orderByDesc("create_time");
        return Result.OK(projectService.page(new Page<>(pageNo, pageSize), queryWrapper));
    }

    @Operation(summary = "项目-按客户查询")
    @GetMapping("/listByCustomer")
    public Result<List<AssetProject>> listByCustomer(@RequestParam(name = "customerId") String customerId) {
        return Result.OK(projectService.listByCustomerId(customerId));
    }

    @AutoLog(value = "项目-添加")
    @Operation(summary = "项目-添加")
    @PostMapping("/add")
    public Result<AssetProject> add(@RequestBody AssetProject project) {
        if (StringUtils.isBlank(project.getProjectCode()) && StringUtils.isNotBlank(project.getProjectName())) {
            project.setProjectCode("P-" + System.currentTimeMillis());
        }
        if (StringUtils.isBlank(project.getStatus())) {
            project.setStatus("进行中");
        }
        projectService.save(project);
        return Result.OK("添加成功！", project);
    }

    @AutoLog(value = "项目-编辑")
    @Operation(summary = "项目-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody AssetProject project) {
        projectService.updateById(project);
        return Result.OK("编辑成功!");
    }

    @AutoLog(value = "项目-删除")
    @Operation(summary = "项目-删除")
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        projectService.removeById(id);
        return Result.OK("删除成功!");
    }

    @AutoLog(value = "项目-批量删除")
    @Operation(summary = "项目-批量删除")
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        projectService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    @Operation(summary = "项目-通过id查询")
    @GetMapping("/queryById")
    public Result<AssetProject> queryById(@RequestParam(name = "id") String id) {
        return Result.OK(projectService.getById(id));
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】项目CRUD与按客户查询-----------
