package org.jeecg.modules.insp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.insp.entity.InspEquipment;

public interface IInspEquipmentService extends IService<InspEquipment> {
    InspEquipment getByEquipCode(String equipCode);
}
