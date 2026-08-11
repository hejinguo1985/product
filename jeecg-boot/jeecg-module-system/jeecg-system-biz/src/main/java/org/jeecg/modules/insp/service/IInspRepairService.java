package org.jeecg.modules.insp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.insp.entity.InspEquipment;
import org.jeecg.modules.insp.entity.InspRecord;
import org.jeecg.modules.insp.entity.InspRepair;

public interface IInspRepairService extends IService<InspRepair> {
    InspRepair createFromRecord(InspRecord record, InspEquipment equipment, String exceptionType, String description, String photos);
}
