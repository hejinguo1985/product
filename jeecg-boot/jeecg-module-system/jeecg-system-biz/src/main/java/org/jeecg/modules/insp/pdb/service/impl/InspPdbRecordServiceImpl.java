package org.jeecg.modules.insp.pdb.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.insp.notify.InspNotifyService;
import org.jeecg.modules.insp.pdb.entity.InspPdbEquip;
import org.jeecg.modules.insp.pdb.entity.InspPdbRecord;
import org.jeecg.modules.insp.pdb.entity.InspPdbRecordItem;
import org.jeecg.modules.insp.pdb.mapper.InspPdbRecordMapper;
import org.jeecg.modules.insp.pdb.service.IInspPdbEquipService;
import org.jeecg.modules.insp.pdb.service.IInspPdbRecordItemService;
import org.jeecg.modules.insp.pdb.service.IInspPdbRecordService;
import org.jeecg.modules.insp.pdb.service.IInspPdbRepairService;
import org.jeecg.modules.insp.pdb.vo.InspPdbSubmitVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public class InspPdbRecordServiceImpl extends ServiceImpl<InspPdbRecordMapper, InspPdbRecord> implements IInspPdbRecordService {

    @Autowired
    private IInspPdbEquipService equipService;
    @Autowired
    private IInspPdbRecordItemService recordItemService;
    @Autowired
    private IInspPdbRepairService repairService;
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
    @Autowired
    private InspNotifyService notifyService;
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InspPdbRecord submitInspection(InspPdbSubmitVO vo, String inspector) {
        InspPdbEquip equipment = null;
        if (StringUtils.isNotBlank(vo.getEquipId())) {
            equipment = equipService.getById(vo.getEquipId());
        } else if (StringUtils.isNotBlank(vo.getEquipCode())) {
            equipment = equipService.getByEquipCode(vo.getEquipCode());
        }
        if (equipment == null) {
            throw new JeecgBootException("设备不存在，请检查设备编码");
        }

        String result = StringUtils.defaultIfBlank(vo.getResult(), "正常");
        String inspType = StringUtils.defaultIfBlank(vo.getInspType(), "日常巡检");
        List<InspPdbRecordItem> items = vo.getItems();
        if (items != null) {
            for (InspPdbRecordItem item : items) {
                if ("异常".equals(item.getItemValue())) {
                    result = "异常";
                    break;
                }
            }
        }
        if ("故障报修".equals(inspType)) {
            result = "异常";
        }

        InspPdbRecord record = new InspPdbRecord();
        record.setEquipId(equipment.getId());
        record.setEquipCode(equipment.getEquipCode());
        record.setEquipName(equipment.getEquipName());
        record.setInspType(inspType);
        record.setResult(result);
        record.setExceptionType(vo.getExceptionType());
        record.setInspector(inspector);
        record.setInspTime(new Date());
        record.setLocation(StringUtils.defaultIfBlank(vo.getLocation(), equipment.getLocation()));
        record.setRemark(vo.getRemark());
        record.setPhotos(vo.getPhotos());
        //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        record.setGpsLat(vo.getGpsLat());
        record.setGpsLng(vo.getGpsLng());
        record.setGpsAddress(vo.getGpsAddress());
        record.setClientInfo(vo.getClientInfo());
        //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        this.save(record);

        if (items != null && !items.isEmpty()) {
            for (InspPdbRecordItem item : items) {
                item.setId(null);
                item.setRecordId(record.getId());
            }
            recordItemService.saveBatch(items);
        }

        equipment.setLastInspTime(record.getInspTime());
        equipment.setLastInspResult(result);
        if (!"停用".equals(equipment.getStatus())) {
            equipment.setStatus(result);
        }
        if (equipment.getInspCycleDays() != null && equipment.getInspCycleDays() > 0) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(record.getInspTime());
            cal.add(Calendar.DAY_OF_MONTH, equipment.getInspCycleDays());
            equipment.setNextInspDate(cal.getTime());
        }
        equipService.updateById(equipment);

        if ("异常".equals(result) || "故障报修".equals(record.getInspType())) {
            repairService.createFromRecord(record, equipment, vo.getExceptionType(), vo.getRemark(), vo.getPhotos());
            //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
            notifyService.notifyAbnormal(
                    InspNotifyService.MODULE_PDB,
                    equipment.getEquipName(),
                    equipment.getEquipCode(),
                    vo.getExceptionType(),
                    inspector,
                    record.getInspType(),
                    equipment.getResponsible(),
                    equipment.getRepairContact()
            );
            //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
        }
        return record;
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
