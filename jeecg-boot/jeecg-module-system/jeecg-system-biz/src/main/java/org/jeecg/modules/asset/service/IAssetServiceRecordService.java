package org.jeecg.modules.asset.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.asset.entity.AssetServiceRecord;

import java.util.List;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】现场服务记录Service-----------
public interface IAssetServiceRecordService extends IService<AssetServiceRecord> {
    List<AssetServiceRecord> listByEquipId(String equipId);
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】现场服务记录Service-----------
