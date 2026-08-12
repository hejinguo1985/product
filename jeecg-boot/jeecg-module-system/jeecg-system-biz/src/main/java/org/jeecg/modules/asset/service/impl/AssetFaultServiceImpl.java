package org.jeecg.modules.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.asset.entity.AssetFault;
import org.jeecg.modules.asset.mapper.AssetFaultMapper;
import org.jeecg.modules.asset.service.IAssetFaultService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】故障工单Service实现-----------
@Service
public class AssetFaultServiceImpl extends ServiceImpl<AssetFaultMapper, AssetFault> implements IAssetFaultService {

    @Override
    public List<AssetFault> listByEquipId(String equipId) {
        if (StringUtils.isBlank(equipId)) {
            return Collections.emptyList();
        }
        return this.list(new LambdaQueryWrapper<AssetFault>()
                .eq(AssetFault::getEquipId, equipId)
                .orderByDesc(AssetFault::getReportTime));
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】故障工单Service实现-----------
