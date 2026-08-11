package org.jeecg.modules.insp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.insp.entity.InspEquipment;
import org.jeecg.modules.insp.entity.InspRecord;
import org.jeecg.modules.insp.entity.InspRecordItem;
import org.jeecg.modules.insp.mapper.InspRecordMapper;
import org.jeecg.modules.insp.notify.InspNotifyService;
import org.jeecg.modules.insp.service.IInspEquipmentService;
import org.jeecg.modules.insp.service.IInspRecordItemService;
import org.jeecg.modules.insp.service.IInspRecordService;
import org.jeecg.modules.insp.service.IInspRepairService;
import org.jeecg.modules.insp.vo.InspSubmitVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class InspRecordServiceImpl extends ServiceImpl<InspRecordMapper, InspRecord> implements IInspRecordService {

    @Autowired
    private IInspEquipmentService equipmentService;
    @Autowired
    private IInspRecordItemService recordItemService;
    @Autowired
    private IInspRepairService repairService;
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
    @Autowired
    private InspNotifyService notifyService;
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】提交巡检并回写设备状态-----------
    @Override
    @Transactional(rollbackFor = Exception.class)
    public InspRecord submitInspection(InspSubmitVO vo, String inspector) {
        InspEquipment equipment = null;
        if (StringUtils.isNotBlank(vo.getEquipId())) {
            equipment = equipmentService.getById(vo.getEquipId());
        } else if (StringUtils.isNotBlank(vo.getEquipCode())) {
            equipment = equipmentService.getByEquipCode(vo.getEquipCode());
        }
        if (equipment == null) {
            throw new JeecgBootException("设备不存在，请检查设备编码");
        }

        String result = StringUtils.defaultIfBlank(vo.getResult(), "正常");
        String inspType = StringUtils.defaultIfBlank(vo.getInspType(), "日常巡检");
        List<InspRecordItem> items = vo.getItems();
        if (items != null) {
            for (InspRecordItem item : items) {
                if ("异常".equals(item.getItemValue())) {
                    result = "异常";
                    break;
                }
            }
        }
        //update-begin---author:hejg ---date:2026-08-11 for：【设备巡检】故障报修强制记为异常-----------
        if ("故障报修".equals(inspType)) {
            result = "异常";
        }
        //update-end---author:hejg ---date:2026-08-11 for：【设备巡检】故障报修强制记为异常-----------

        InspRecord record = new InspRecord();
        record.setEquipId(equipment.getId());
        record.setEquipCode(equipment.getEquipCode());
        record.setEquipName(equipment.getEquipName());
        record.setTypeId(equipment.getTypeId());
        record.setTypeName(equipment.getTypeName());
        record.setInspType(inspType);
        record.setResult(result);
        record.setExceptionType(vo.getExceptionType());
        record.setInspector(inspector);
        record.setInspTime(new Date());
        record.setLocation(StringUtils.defaultIfBlank(vo.getLocation(), equipment.getLocation()));
        //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】通用H5扫码提交-----------
        String remark = vo.getRemark();
        if (StringUtils.isNotBlank(vo.getGpsAddress()) || StringUtils.isNotBlank(vo.getGpsLat())) {
            String gpsInfo = StringUtils.defaultIfBlank(vo.getGpsAddress(),
                    "GPS:" + StringUtils.defaultString(vo.getGpsLat()) + "," + StringUtils.defaultString(vo.getGpsLng()));
            remark = StringUtils.isBlank(remark) ? ("定位：" + gpsInfo) : (remark + "；定位：" + gpsInfo);
        }
        record.setRemark(remark);
        //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】通用H5扫码提交-----------
        record.setPhotos(vo.getPhotos());
        this.save(record);

        if (items != null && !items.isEmpty()) {
            for (InspRecordItem item : items) {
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
        equipmentService.updateById(equipment);

        //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】对照草料异常自动进入维修闭环-----------
        if ("异常".equals(result) || "故障报修".equals(record.getInspType())) {
            repairService.createFromRecord(record, equipment, vo.getExceptionType(), vo.getRemark(), vo.getPhotos());
            //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
            notifyService.notifyAbnormal(
                    InspNotifyService.MODULE_GENERAL,
                    equipment.getEquipName(),
                    equipment.getEquipCode(),
                    vo.getExceptionType(),
                    inspector,
                    record.getInspType(),
                    equipment.getResponsible()
            );
            //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
        }
        //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】对照草料异常自动进入维修闭环-----------
        return record;
    }
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】提交巡检并回写设备状态-----------
}
