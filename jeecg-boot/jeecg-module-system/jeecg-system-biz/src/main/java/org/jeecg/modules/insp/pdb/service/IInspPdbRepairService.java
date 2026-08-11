package org.jeecg.modules.insp.pdb.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.insp.pdb.entity.InspPdbEquip;
import org.jeecg.modules.insp.pdb.entity.InspPdbRecord;
import org.jeecg.modules.insp.pdb.entity.InspPdbRepair;

//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public interface IInspPdbRepairService extends IService<InspPdbRepair> {
    InspPdbRepair createFromRecord(InspPdbRecord record, InspPdbEquip equipment, String exceptionType, String description, String photos);

    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
    /**
     * 更新维修进度（含待验收/验收通过驳回）
     */
    void updateProgress(InspPdbRepair body, String defaultHandler);
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
