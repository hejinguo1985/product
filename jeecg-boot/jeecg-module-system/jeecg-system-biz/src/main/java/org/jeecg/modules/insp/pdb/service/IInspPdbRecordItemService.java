package org.jeecg.modules.insp.pdb.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.insp.pdb.entity.InspPdbRecordItem;

import java.util.List;

//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public interface IInspPdbRecordItemService extends IService<InspPdbRecordItem> {
    List<InspPdbRecordItem> listByRecordId(String recordId);
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
