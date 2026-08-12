package org.jeecg.modules.asset.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.asset.entity.AssetEquipment;

import java.util.List;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备台账Service-----------
public interface IAssetEquipmentService extends IService<AssetEquipment> {
    AssetEquipment getByEquipCode(String equipCode);

    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】扫码忽略租户查设备-----------
    AssetEquipment getByEquipCodeIgnoreTenant(String equipCode);
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】扫码忽略租户查设备-----------

    /**
     * 导入设备（当前租户内按型号/客户/项目名称解析；编码租户内唯一）
     * @return 结果说明
     */
    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备Excel导入-----------
    String importEquipments(List<AssetEquipment> list);
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备Excel导入-----------
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备台账Service-----------
