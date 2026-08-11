package org.jeecg.modules.insp.pdb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.insp.pdb.entity.InspPdbEquip;
import org.jeecg.modules.insp.pdb.mapper.InspPdbEquipMapper;
import org.jeecg.modules.insp.pdb.service.IInspPdbEquipService;
import org.springframework.stereotype.Service;

@Service
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public class InspPdbEquipServiceImpl extends ServiceImpl<InspPdbEquipMapper, InspPdbEquip> implements IInspPdbEquipService {

    @Override
    public InspPdbEquip getByEquipCode(String equipCode) {
        return this.getOne(new LambdaQueryWrapper<InspPdbEquip>()
                .eq(InspPdbEquip::getEquipCode, equipCode)
                .last("limit 1"));
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
