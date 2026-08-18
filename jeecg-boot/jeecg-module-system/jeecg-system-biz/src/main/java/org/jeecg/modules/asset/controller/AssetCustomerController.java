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
import org.jeecg.modules.asset.entity.AssetCustomer;
import org.jeecg.modules.asset.entity.AssetCustomerContact;
import org.jeecg.modules.asset.service.IAssetCustomerContactService;
import org.jeecg.modules.asset.service.IAssetCustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 一物一码-客户管理
 */
@Slf4j
@Tag(name = "一物一码-客户")
@RestController
@RequestMapping("/asset/customer")
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】客户与联系人API-----------
public class AssetCustomerController extends JeecgController<AssetCustomer, IAssetCustomerService> {

    @Autowired
    private IAssetCustomerService customerService;
    @Autowired
    private IAssetCustomerContactService contactService;

    @Operation(summary = "客户-分页列表")
    @PermissionData(pageComponent = "asset/customer/index")
    @GetMapping("/list")
    public Result<IPage<AssetCustomer>> list(AssetCustomer customer,
                                             @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                             @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                             HttpServletRequest req) {
        QueryWrapper<AssetCustomer> queryWrapper = QueryGenerator.initQueryWrapper(customer, req.getParameterMap());
        queryWrapper.orderByDesc("create_time");
        return Result.OK(customerService.page(new Page<>(pageNo, pageSize), queryWrapper));
    }

    @AutoLog(value = "客户-添加")
    @Operation(summary = "客户-添加")
    @PostMapping("/add")
    public Result<AssetCustomer> add(@RequestBody AssetCustomer customer) {
        //update-begin---author:hejg ---date:2026-08-13 for：【一物一码】客户编码未填时按 C+年月日+流水号生成-----------
        if (StringUtils.isBlank(customer.getCustomerCode())) {
            customer.setCustomerCode(customerService.generateCustomerCode());
        } else {
            customer.setCustomerCode(customer.getCustomerCode().trim());
            if (customerService.existsCustomerCode(customer.getCustomerCode(), null)) {
                return Result.error("客户编码已存在：" + customer.getCustomerCode());
            }
        }
        //update-end---author:hejg ---date:2026-08-13 for：【一物一码】客户编码未填时按 C+年月日+流水号生成-----------
        if (StringUtils.isBlank(customer.getStatus())) {
            customer.setStatus("启用");
        }
        customerService.save(customer);
        return Result.OK("添加成功！", customer);
    }

    @AutoLog(value = "客户-编辑")
    @Operation(summary = "客户-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody AssetCustomer customer) {
        //update-begin---author:hejg ---date:2026-08-13 for：【一物一码】编辑时校验客户编码唯一-----------
        if (StringUtils.isNotBlank(customer.getCustomerCode())) {
            customer.setCustomerCode(customer.getCustomerCode().trim());
            if (customerService.existsCustomerCode(customer.getCustomerCode(), customer.getId())) {
                return Result.error("客户编码已存在：" + customer.getCustomerCode());
            }
        }
        //update-end---author:hejg ---date:2026-08-13 for：【一物一码】编辑时校验客户编码唯一-----------
        customerService.updateById(customer);
        return Result.OK("编辑成功!");
    }

    @AutoLog(value = "客户-删除")
    @Operation(summary = "客户-删除")
    @DeleteMapping("/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        customerService.removeById(id);
        return Result.OK("删除成功!");
    }

    @AutoLog(value = "客户-批量删除")
    @Operation(summary = "客户-批量删除")
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        customerService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    @Operation(summary = "客户-通过id查询")
    @GetMapping("/queryById")
    public Result<AssetCustomer> queryById(@RequestParam(name = "id") String id) {
        return Result.OK(customerService.getById(id));
    }

    @Operation(summary = "客户联系人-列表")
    @GetMapping("/contacts")
    public Result<List<AssetCustomerContact>> contacts(@RequestParam(name = "customerId") String customerId) {
        return Result.OK(contactService.listByCustomerId(customerId));
    }

    @AutoLog(value = "客户联系人-保存")
    @Operation(summary = "客户联系人-保存(新增或更新)")
    @PostMapping("/contacts")
    public Result<AssetCustomerContact> saveContact(@RequestBody AssetCustomerContact contact) {
        if (StringUtils.isBlank(contact.getCustomerId())) {
            return Result.error("客户ID不能为空");
        }
        if (StringUtils.isBlank(contact.getContactName())) {
            return Result.error("联系人姓名不能为空");
        }
        if (StringUtils.isBlank(contact.getId())) {
            contactService.save(contact);
        } else {
            contactService.updateById(contact);
        }
        return Result.OK("保存成功！", contact);
    }

    @AutoLog(value = "客户联系人-删除")
    @Operation(summary = "客户联系人-删除")
    @DeleteMapping("/contacts/delete")
    public Result<String> deleteContact(@RequestParam(name = "id") String id) {
        contactService.removeById(id);
        return Result.OK("删除成功!");
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】客户与联系人API-----------
