package org.jeecg.modules.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.asset.entity.AssetCustomer;
import org.jeecg.modules.asset.entity.AssetEquipType;
import org.jeecg.modules.asset.entity.AssetEquipment;
import org.jeecg.modules.asset.entity.AssetProject;
import org.jeecg.modules.asset.mapper.AssetEquipmentMapper;
import org.jeecg.modules.asset.service.IAssetCustomerService;
import org.jeecg.modules.asset.service.IAssetEquipTypeService;
import org.jeecg.modules.asset.service.IAssetEquipmentService;
import org.jeecg.modules.asset.service.IAssetProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备台账Service实现-----------
@Service
public class AssetEquipmentServiceImpl extends ServiceImpl<AssetEquipmentMapper, AssetEquipment>
        implements IAssetEquipmentService {

    @Autowired
    private IAssetEquipTypeService equipTypeService;
    @Autowired
    private IAssetCustomerService customerService;
    @Autowired
    private IAssetProjectService projectService;

    @Override
    public AssetEquipment getByEquipCode(String equipCode) {
        return this.getOne(new LambdaQueryWrapper<AssetEquipment>()
                .eq(AssetEquipment::getEquipCode, equipCode)
                .last("limit 1"));
    }

    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】扫码忽略租户查设备-----------
    @Override
    public AssetEquipment getByEquipCodeIgnoreTenant(String equipCode) {
        if (StringUtils.isBlank(equipCode)) {
            return null;
        }
        return this.baseMapper.getByEquipCodeIgnoreTenant(equipCode.trim());
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】扫码忽略租户查设备-----------

    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备Excel导入（租户内解析）-----------
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importEquipments(List<AssetEquipment> list) {
        if (list == null || list.isEmpty()) {
            return "导入数据为空";
        }
        Map<String, AssetEquipType> typeCache = new HashMap<>();
        Map<String, AssetCustomer> customerCache = new HashMap<>();
        Map<String, AssetProject> projectCache = new HashMap<>();
        List<String> errors = new ArrayList<>();
        List<AssetEquipment> toSave = new ArrayList<>();
        int row = 1;
        for (AssetEquipment item : list) {
            row++;
            if (item == null || StringUtils.isBlank(item.getEquipName())) {
                errors.add("第" + row + "行：设备名称不能为空");
                continue;
            }
            if (StringUtils.isBlank(item.getEquipCode())) {
                item.setEquipCode("AS-" + System.currentTimeMillis() + "-" + row);
            } else {
                AssetEquipment exists = getByEquipCode(item.getEquipCode().trim());
                if (exists != null) {
                    errors.add("第" + row + "行：设备编码已存在「" + item.getEquipCode() + "」（当前租户）");
                    continue;
                }
                item.setEquipCode(item.getEquipCode().trim());
            }
            if (StringUtils.isBlank(item.getStatus())) {
                item.setStatus("正常");
            }
            if (item.getCustomerCanViewDrawing() == null) {
                item.setCustomerCanViewDrawing(0);
            }
            if (!resolveType(item, typeCache, errors, row)) {
                continue;
            }
            if (!resolveCustomer(item, customerCache, errors, row)) {
                continue;
            }
            if (!resolveProject(item, projectCache, errors, row)) {
                continue;
            }
            toSave.add(item);
        }
        if (!toSave.isEmpty()) {
            this.saveBatch(toSave);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("成功导入 ").append(toSave.size()).append(" 条");
        if (!errors.isEmpty()) {
            sb.append("，失败 ").append(errors.size()).append(" 条：");
            int show = Math.min(errors.size(), 8);
            for (int i = 0; i < show; i++) {
                sb.append(errors.get(i));
                if (i < show - 1) {
                    sb.append("；");
                }
            }
            if (errors.size() > show) {
                sb.append("…");
            }
        }
        if (toSave.isEmpty() && !errors.isEmpty()) {
            throw new RuntimeException(sb.toString());
        }
        return sb.toString();
    }

    private boolean resolveType(AssetEquipment item, Map<String, AssetEquipType> cache,
                                List<String> errors, int row) {
        if (StringUtils.isNotBlank(item.getTypeId())) {
            return true;
        }
        if (StringUtils.isBlank(item.getTypeName())) {
            return true;
        }
        String key = item.getTypeName().trim();
        AssetEquipType type = cache.get(key);
        if (type == null) {
            type = equipTypeService.lambdaQuery()
                    .eq(AssetEquipType::getTypeName, key)
                    .last("limit 1")
                    .one();
            if (type != null) {
                cache.put(key, type);
            }
        }
        if (type == null) {
            errors.add("第" + row + "行：型号「" + key + "」在当前租户不存在，请先在产品型号中维护");
            return false;
        }
        item.setTypeId(type.getId());
        item.setTypeName(type.getTypeName());
        return true;
    }

    private boolean resolveCustomer(AssetEquipment item, Map<String, AssetCustomer> cache,
                                    List<String> errors, int row) {
        if (StringUtils.isNotBlank(item.getCustomerId())) {
            return true;
        }
        if (StringUtils.isBlank(item.getCustomerName())) {
            return true;
        }
        String key = item.getCustomerName().trim();
        AssetCustomer customer = cache.get(key);
        if (customer == null) {
            customer = customerService.lambdaQuery()
                    .eq(AssetCustomer::getCustomerName, key)
                    .last("limit 1")
                    .one();
            if (customer != null) {
                cache.put(key, customer);
            }
        }
        if (customer == null) {
            errors.add("第" + row + "行：客户「" + key + "」在当前租户不存在，请先维护客户");
            return false;
        }
        item.setCustomerId(customer.getId());
        item.setCustomerName(customer.getCustomerName());
        return true;
    }

    private boolean resolveProject(AssetEquipment item, Map<String, AssetProject> cache,
                                   List<String> errors, int row) {
        if (StringUtils.isNotBlank(item.getProjectId())) {
            return true;
        }
        if (StringUtils.isBlank(item.getProjectName())) {
            return true;
        }
        String key = item.getProjectName().trim();
        String cacheKey = (item.getCustomerId() == null ? "" : item.getCustomerId()) + "|" + key;
        AssetProject project = cache.get(cacheKey);
        if (project == null) {
            LambdaQueryWrapper<AssetProject> qw = new LambdaQueryWrapper<AssetProject>()
                    .eq(AssetProject::getProjectName, key)
                    .last("limit 1");
            if (StringUtils.isNotBlank(item.getCustomerId())) {
                qw.eq(AssetProject::getCustomerId, item.getCustomerId());
            }
            project = projectService.getOne(qw);
            if (project != null) {
                cache.put(cacheKey, project);
            }
        }
        if (project == null) {
            errors.add("第" + row + "行：项目「" + key + "」在当前租户不存在，请先维护项目");
            return false;
        }
        item.setProjectId(project.getId());
        item.setProjectName(project.getProjectName());
        if (StringUtils.isBlank(item.getCustomerId()) && StringUtils.isNotBlank(project.getCustomerId())) {
            item.setCustomerId(project.getCustomerId());
            AssetCustomer c = customerService.getById(project.getCustomerId());
            if (c != null) {
                item.setCustomerName(c.getCustomerName());
            }
        }
        return true;
    }
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备Excel导入（租户内解析）-----------
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备台账Service实现-----------
