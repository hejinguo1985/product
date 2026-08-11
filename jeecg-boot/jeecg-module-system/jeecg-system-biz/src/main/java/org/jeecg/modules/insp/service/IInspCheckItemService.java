package org.jeecg.modules.insp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.insp.entity.InspCheckItem;

import java.util.List;

public interface IInspCheckItemService extends IService<InspCheckItem> {
    List<InspCheckItem> listByTypeId(String typeId);
}
