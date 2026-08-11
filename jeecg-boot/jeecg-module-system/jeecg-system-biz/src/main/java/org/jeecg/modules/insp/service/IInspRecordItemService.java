package org.jeecg.modules.insp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.insp.entity.InspRecordItem;

import java.util.List;

public interface IInspRecordItemService extends IService<InspRecordItem> {
    List<InspRecordItem> listByRecordId(String recordId);
}
