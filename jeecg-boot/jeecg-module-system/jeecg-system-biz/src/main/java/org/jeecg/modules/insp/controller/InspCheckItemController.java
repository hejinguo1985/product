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
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.insp.entity.InspCheckItem;
import org.jeecg.modules.insp.service.IInspCheckItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 巡检检查项
 */
@Slf4j
@Tag(name = "巡检检查项")
@RestController
@RequestMapping("/insp/checkItem")
public class InspCheckItemController extends JeecgController<InspCheckItem, IInspCheckItemService> {

    @Autowired
    private IInspCheckItemService checkItemService;

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】检查项CRUD-----------
    @Operation(summary = "检查项-分页列表")
    @GetMapping("/list")
    public Result<IPage<InspCheckItem>> list(InspCheckItem checkItem,
                                             @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                             @RequestParam(name = "pageSize", defaultValue = "100") Integer pageSize,
                                             HttpServletRequest req) {
        QueryWrapper<InspCheckItem> queryWrapper = QueryGenerator.initQueryWrapper(checkItem, req.getParameterMap());
        queryWrapper.orderByAsc("sort_no");
        Page<InspCheckItem> page = new Page<>(pageNo, pageSize);
        return Result.OK(checkItemService.page(page, queryWrapper));
    }

    @Operation(summary = "检查项-按设备类型查询")
    @GetMapping("/listByType")
    public Result<List<InspCheckItem>> listByType(@RequestParam(name = "typeId") String typeId) {
        return Result.OK(checkItemService.listByTypeId(typeId));
    }

    @AutoLog(value = "检查项-添加")
    @Operation(summary = "检查项-添加")
    @PostMapping("/add")
    public Result<String> add(@RequestBody InspCheckItem checkItem) {
        checkItemService.save(checkItem);
        return Result.OK("添加成功！");
    }

    @AutoLog(value = "检查项-编辑")
    @Operation(summary = "检查项-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody InspCheckItem checkItem) {
        checkItemService.updateById(checkItem);
        return Result.OK("编辑成功!");
    }

    @AutoLog(value = "检查项-删除")
    @Operation(summary = "检查项-删除")
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        checkItemService.removeById(id);
        return Result.OK("删除成功!");
    }

    @AutoLog(value = "检查项-批量删除")
    @Operation(summary = "检查项-批量删除")
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        checkItemService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】检查项CRUD-----------
}
