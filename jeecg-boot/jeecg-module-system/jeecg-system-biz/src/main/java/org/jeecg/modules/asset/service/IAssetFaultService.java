package org.jeecg.modules.asset.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.asset.entity.AssetFault;

import java.util.List;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】故障工单Service-----------
public interface IAssetFaultService extends IService<AssetFault> {
    List<AssetFault> listByEquipId(String equipId);
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】故障工单Service-----------
