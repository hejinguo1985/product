package org.jeecg.modules.insp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.insp.entity.InspEquipment;
import org.jeecg.modules.insp.mapper.InspEquipmentMapper;
import org.jeecg.modules.insp.service.IInspEquipmentService;
import org.springframework.stereotype.Service;

@Service
public class InspEquipmentServiceImpl extends ServiceImpl<InspEquipmentMapper, InspEquipment> implements IInspEquipmentService {

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】按编码查询设备-----------
    @Override
    public InspEquipment getByEquipCode(String equipCode) {
        return this.getOne(new LambdaQueryWrapper<InspEquipment>()
                .eq(InspEquipment::getEquipCode, equipCode)
                .last("limit 1"));
    }
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】按编码查询设备-----------
}
