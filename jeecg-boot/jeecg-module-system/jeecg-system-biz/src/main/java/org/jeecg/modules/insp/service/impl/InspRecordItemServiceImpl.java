package org.jeecg.modules.insp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.insp.entity.InspRecordItem;
import org.jeecg.modules.insp.mapper.InspRecordItemMapper;
import org.jeecg.modules.insp.service.IInspRecordItemService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InspRecordItemServiceImpl extends ServiceImpl<InspRecordItemMapper, InspRecordItem> implements IInspRecordItemService {

    @Override
    public List<InspRecordItem> listByRecordId(String recordId) {
        return this.list(new LambdaQueryWrapper<InspRecordItem>()
                .eq(InspRecordItem::getRecordId, recordId));
    }
}
