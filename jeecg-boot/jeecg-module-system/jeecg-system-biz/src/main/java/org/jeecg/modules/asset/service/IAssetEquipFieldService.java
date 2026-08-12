package org.jeecg.modules.asset.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.asset.entity.AssetEquipField;

import java.util.List;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】型号参数字段Service-----------
public interface IAssetEquipFieldService extends IService<AssetEquipField> {
    List<AssetEquipField> listByTypeId(String typeId);
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】型号参数字段Service-----------
