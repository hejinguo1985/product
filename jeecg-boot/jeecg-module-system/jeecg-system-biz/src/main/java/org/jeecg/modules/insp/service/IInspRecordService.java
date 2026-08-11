package org.jeecg.modules.insp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.insp.entity.InspRecord;
import org.jeecg.modules.insp.vo.InspSubmitVO;

public interface IInspRecordService extends IService<InspRecord> {
    /**
     * 提交巡检（更新设备状态 + 保存明细）
     */
    InspRecord submitInspection(InspSubmitVO vo, String inspector);
}
