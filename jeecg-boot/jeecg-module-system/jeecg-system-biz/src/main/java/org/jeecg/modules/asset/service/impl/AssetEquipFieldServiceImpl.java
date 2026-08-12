package org.jeecg.modules.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.asset.entity.AssetEquipField;
import org.jeecg.modules.asset.mapper.AssetEquipFieldMapper;
import org.jeecg.modules.asset.service.IAssetEquipFieldService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】型号参数字段Service实现-----------
@Service
public class AssetEquipFieldServiceImpl extends ServiceImpl<AssetEquipFieldMapper, AssetEquipField>
        implements IAssetEquipFieldService {

    @Override
    public List<AssetEquipField> listByTypeId(String typeId) {
        if (StringUtils.isBlank(typeId)) {
            return Collections.emptyList();
        }
        return this.list(new LambdaQueryWrapper<AssetEquipField>()
                .eq(AssetEquipField::getTypeId, typeId)
                .orderByAsc(AssetEquipField::getSortNo)
                .orderByAsc(AssetEquipField::getCreateTime));
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】型号参数字段Service实现-----------
