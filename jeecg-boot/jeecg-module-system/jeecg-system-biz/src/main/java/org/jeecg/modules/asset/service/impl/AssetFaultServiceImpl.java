package org.jeecg.modules.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.asset.entity.AssetFault;
import org.jeecg.modules.asset.mapper.AssetFaultMapper;
import org.jeecg.modules.asset.service.IAssetFaultService;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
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

    //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】工单号与我的申报-----------
    @Override
    public synchronized String nextFaultNo() {
        String day = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String prefix = "WO" + day;
        long cnt = this.count(new LambdaQueryWrapper<AssetFault>()
                .likeRight(AssetFault::getFaultNo, prefix));
        return prefix + String.format("%03d", cnt + 1);
    }

    @Override
    public List<AssetFault> listByReporterUsername(String username) {
        if (StringUtils.isBlank(username)) {
            return Collections.emptyList();
        }
        return this.list(new LambdaQueryWrapper<AssetFault>()
                .eq(AssetFault::getReporterUsername, username)
                .orderByDesc(AssetFault::getReportTime));
    }
    //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】工单号与我的申报-----------
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】故障工单Service实现-----------
