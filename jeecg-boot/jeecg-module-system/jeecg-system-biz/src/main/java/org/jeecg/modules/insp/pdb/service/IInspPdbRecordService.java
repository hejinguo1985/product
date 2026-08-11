package org.jeecg.modules.insp.pdb.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.insp.pdb.entity.InspPdbRecord;
import org.jeecg.modules.insp.pdb.vo.InspPdbSubmitVO;

//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public interface IInspPdbRecordService extends IService<InspPdbRecord> {
    /**
     * 提交配电箱巡检（更新设备状态 + 保存明细）
     */
    InspPdbRecord submitInspection(InspPdbSubmitVO vo, String inspector);
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
