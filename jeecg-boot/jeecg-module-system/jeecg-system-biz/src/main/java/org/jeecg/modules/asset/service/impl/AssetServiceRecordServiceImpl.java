package org.jeecg.modules.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.asset.entity.AssetServiceRecord;
import org.jeecg.modules.asset.mapper.AssetServiceRecordMapper;
import org.jeecg.modules.asset.service.IAssetServiceRecordService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】现场服务记录Service实现-----------
@Service
public class AssetServiceRecordServiceImpl extends ServiceImpl<AssetServiceRecordMapper, AssetServiceRecord>
        implements IAssetServiceRecordService {

    @Override
    public List<AssetServiceRecord> listByEquipId(String equipId) {
        if (StringUtils.isBlank(equipId)) {
            return Collections.emptyList();
        }
        return this.list(new LambdaQueryWrapper<AssetServiceRecord>()
                .eq(AssetServiceRecord::getEquipId, equipId)
                .orderByDesc(AssetServiceRecord::getServiceTime));
    }

    //update-begin---author:hejg ---date:2026-08-17 for：【一物一码】H5我的服务列表-----------
    @Override
    public List<AssetServiceRecord> listByEngineerUsername(String username) {
        if (StringUtils.isBlank(username)) {
            return Collections.emptyList();
        }
        return this.list(new LambdaQueryWrapper<AssetServiceRecord>()
                .and(w -> w.eq(AssetServiceRecord::getEngineerUsername, username)
                        .or()
                        .eq(AssetServiceRecord::getCreateBy, username))
                .orderByDesc(AssetServiceRecord::getServiceTime));
    }

    @Override
    public List<AssetServiceRecord> listByEquipIds(List<String> equipIds) {
        if (equipIds == null || equipIds.isEmpty()) {
            return Collections.emptyList();
        }
        return this.list(new LambdaQueryWrapper<AssetServiceRecord>()
                .in(AssetServiceRecord::getEquipId, equipIds)
                .orderByDesc(AssetServiceRecord::getServiceTime)
                .last("LIMIT 200"));
    }
    //update-end---author:hejg ---date:2026-08-17 for：【一物一码】H5我的服务列表-----------
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】现场服务记录Service实现-----------
