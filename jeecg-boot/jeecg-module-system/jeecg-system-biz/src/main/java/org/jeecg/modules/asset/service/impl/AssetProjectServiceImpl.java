package org.jeecg.modules.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.asset.entity.AssetProject;
import org.jeecg.modules.asset.mapper.AssetProjectMapper;
import org.jeecg.modules.asset.service.IAssetProjectService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】项目Service实现-----------
@Service
public class AssetProjectServiceImpl extends ServiceImpl<AssetProjectMapper, AssetProject> implements IAssetProjectService {

    @Override
    public List<AssetProject> listByCustomerId(String customerId) {
        if (StringUtils.isBlank(customerId)) {
            return Collections.emptyList();
        }
        return this.list(new LambdaQueryWrapper<AssetProject>()
                .eq(AssetProject::getCustomerId, customerId)
                .orderByDesc(AssetProject::getCreateTime));
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】项目Service实现-----------
