package org.jeecg.modules.insp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.insp.entity.InspCheckItem;
import org.jeecg.modules.insp.mapper.InspCheckItemMapper;
import org.jeecg.modules.insp.service.IInspCheckItemService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InspCheckItemServiceImpl extends ServiceImpl<InspCheckItemMapper, InspCheckItem> implements IInspCheckItemService {

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】按类型查询检查项-----------
    @Override
    public List<InspCheckItem> listByTypeId(String typeId) {
        return this.list(new LambdaQueryWrapper<InspCheckItem>()
                .eq(InspCheckItem::getTypeId, typeId)
                .orderByAsc(InspCheckItem::getSortNo));
    }
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】按类型查询检查项-----------
}
