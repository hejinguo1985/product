package org.jeecg.modules.insp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.insp.entity.InspEquipment;
import org.jeecg.modules.insp.entity.InspRecord;
import org.jeecg.modules.insp.entity.InspRepair;
import org.jeecg.modules.insp.mapper.InspRepairMapper;
import org.jeecg.modules.insp.service.IInspRepairService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class InspRepairServiceImpl extends ServiceImpl<InspRepairMapper, InspRepair> implements IInspRepairService {

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】异常自动生成维修工单-----------
    @Override
    public InspRepair createFromRecord(InspRecord record, InspEquipment equipment, String exceptionType, String description, String photos) {
        //update-begin---author:hejg ---date:2026-08-11 for：【设备巡检】未完成工单去重合并-----------
        InspRepair open = this.lambdaQuery()
                .eq(InspRepair::getEquipId, equipment.getId())
                .in(InspRepair::getStatus, "待处理", "维修中")
                .orderByDesc(InspRepair::getReportTime)
                .last("limit 1")
                .one();
        if (open != null) {
            open.setRecordId(record.getId());
            open.setExceptionType(StringUtils.defaultIfBlank(exceptionType, open.getExceptionType()));
            open.setTitle(equipment.getEquipName() + " - " + open.getExceptionType());
            if (StringUtils.isNotBlank(description)) {
                open.setDescription(description);
            }
            if (StringUtils.isNotBlank(photos)) {
                open.setPhotos(photos);
            }
            open.setReporter(record.getInspector());
            open.setReportTime(record.getInspTime() != null ? record.getInspTime() : new Date());
            this.updateById(open);
            return open;
        }
        //update-end---author:hejg ---date:2026-08-11 for：【设备巡检】未完成工单去重合并-----------
        InspRepair repair = new InspRepair();
        repair.setRecordId(record.getId());
        repair.setEquipId(equipment.getId());
        repair.setEquipCode(equipment.getEquipCode());
        repair.setEquipName(equipment.getEquipName());
        repair.setTypeName(equipment.getTypeName());
        repair.setExceptionType(StringUtils.defaultIfBlank(exceptionType, "设备异常"));
        repair.setTitle(equipment.getEquipName() + " - " + repair.getExceptionType());
        repair.setDescription(description);
        repair.setPhotos(photos);
        repair.setStatus("待处理");
        repair.setReporter(record.getInspector());
        repair.setReportTime(record.getInspTime() != null ? record.getInspTime() : new Date());
        this.save(repair);
        return repair;
    }
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】异常自动生成维修工单-----------
}
