package org.jeecg.modules.insp.pdb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.insp.pdb.entity.InspPdbRecordItem;
import org.jeecg.modules.insp.pdb.mapper.InspPdbRecordItemMapper;
import org.jeecg.modules.insp.pdb.service.IInspPdbRecordItemService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public class InspPdbRecordItemServiceImpl extends ServiceImpl<InspPdbRecordItemMapper, InspPdbRecordItem> implements IInspPdbRecordItemService {

    @Override
    public List<InspPdbRecordItem> listByRecordId(String recordId) {
        return this.list(new LambdaQueryWrapper<InspPdbRecordItem>()
                .eq(InspPdbRecordItem::getRecordId, recordId));
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
