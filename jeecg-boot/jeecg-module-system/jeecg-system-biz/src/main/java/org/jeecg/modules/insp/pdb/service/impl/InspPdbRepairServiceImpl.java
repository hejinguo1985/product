package org.jeecg.modules.insp.pdb.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.insp.notify.InspNotifyService;
import org.jeecg.modules.insp.pdb.entity.InspPdbEquip;
import org.jeecg.modules.insp.pdb.entity.InspPdbRecord;
import org.jeecg.modules.insp.pdb.entity.InspPdbRepair;
import org.jeecg.modules.insp.pdb.mapper.InspPdbRepairMapper;
import org.jeecg.modules.insp.pdb.service.IInspPdbEquipService;
import org.jeecg.modules.insp.pdb.service.IInspPdbRepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Date;

@Service
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public class InspPdbRepairServiceImpl extends ServiceImpl<InspPdbRepairMapper, InspPdbRepair> implements IInspPdbRepairService {

    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
    @Autowired
    private IInspPdbEquipService equipService;
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
    @Autowired
    private InspNotifyService notifyService;
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------

    @Override
    public InspPdbRepair createFromRecord(InspPdbRecord record, InspPdbEquip equipment, String exceptionType, String description, String photos) {
        InspPdbRepair open = this.lambdaQuery()
                .eq(InspPdbRepair::getEquipId, equipment.getId())
                //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
                .in(InspPdbRepair::getStatus, "待处理", "维修中", "待验收")
                //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
                .orderByDesc(InspPdbRepair::getReportTime)
                .last("limit 1")
                .one();
        if (open != null) {
            open.setRecordId(record.getId());
            open.setExceptionType(StringUtils.defaultIfBlank(exceptionType, open.getExceptionType()));
            open.setTitle(equipment.getEquipName() + " - " + open.getExceptionType());
            if (StringUtils.isNotBlank(description)) {
                open.setDescription(description);
            }
            if (StringUtils.isNotBlank(photos)) {
                open.setPhotos(photos);
            }
            open.setReporter(record.getInspector());
            open.setReportTime(record.getInspTime() != null ? record.getInspTime() : new Date());
            //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
            if (StringUtils.isBlank(open.getHandler()) && StringUtils.isNotBlank(equipment.getRepairContact())) {
                open.setHandler(equipment.getRepairContact());
            }
            //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
            this.updateById(open);
            return open;
        }
        InspPdbRepair repair = new InspPdbRepair();
        repair.setRecordId(record.getId());
        repair.setEquipId(equipment.getId());
        repair.setEquipCode(equipment.getEquipCode());
        repair.setEquipName(equipment.getEquipName());
        repair.setExceptionType(StringUtils.defaultIfBlank(exceptionType, "设备异常"));
        repair.setTitle(equipment.getEquipName() + " - " + repair.getExceptionType());
        repair.setDescription(description);
        repair.setPhotos(photos);
        repair.setStatus("待处理");
        repair.setReporter(record.getInspector());
        //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        if (StringUtils.isNotBlank(equipment.getRepairContact())) {
            repair.setHandler(equipment.getRepairContact());
        }
        //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
        repair.setReportTime(record.getInspTime() != null ? record.getInspTime() : new Date());
        this.save(repair);
        return repair;
    }

    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProgress(InspPdbRepair body, String defaultHandler) {
        if (StringUtils.isBlank(body.getId())) {
            throw new JeecgBootException("工单ID不能为空");
        }
        InspPdbRepair db = this.getById(body.getId());
        if (db == null) {
            throw new JeecgBootException("工单不存在");
        }

        if (StringUtils.isNotBlank(body.getHandleRemark())) {
            db.setHandleRemark(body.getHandleRemark());
        }
        if (StringUtils.isNotBlank(body.getHandlePhotos())) {
            db.setHandlePhotos(body.getHandlePhotos());
        }
        if (StringUtils.isNotBlank(body.getHandler())) {
            db.setHandler(body.getHandler());
        } else if (StringUtils.isNotBlank(defaultHandler) && StringUtils.isBlank(db.getHandler())) {
            db.setHandler(defaultHandler);
        }

        if (StringUtils.isNotBlank(body.getAcceptor())) {
            db.setAcceptor(body.getAcceptor());
        }
        if (StringUtils.isNotBlank(body.getAcceptResult())) {
            db.setAcceptResult(body.getAcceptResult());
        }
        if (StringUtils.isNotBlank(body.getAcceptRemark())) {
            db.setAcceptRemark(body.getAcceptRemark());
        }
        if (StringUtils.isNotBlank(body.getAcceptPhotos())) {
            db.setAcceptPhotos(body.getAcceptPhotos());
        }
        if (body.getAcceptTime() != null) {
            db.setAcceptTime(body.getAcceptTime());
        }

        if (StringUtils.isNotBlank(body.getStatus())) {
            db.setStatus(body.getStatus());
        }

        // 验收驳回：回到维修中
        if ("驳回".equals(db.getAcceptResult())) {
            db.setStatus("维修中");
            db.setFinishTime(null);
            if (db.getAcceptTime() == null) {
                db.setAcceptTime(new Date());
            }
        }

        // 已完成 或 验收通过：闭环完成
        boolean completed = "已完成".equals(db.getStatus()) || "通过".equals(db.getAcceptResult());
        if (completed) {
            if ("通过".equals(db.getAcceptResult())) {
                db.setStatus("已完成");
                if (db.getAcceptTime() == null) {
                    db.setAcceptTime(new Date());
                }
            }
            if (db.getFinishTime() == null) {
                db.setFinishTime(new Date());
            }
        } else if ("待验收".equals(db.getStatus())) {
            // 待验收不恢复设备正常、不写完成时间
            db.setFinishTime(null);
        } else if (!"已完成".equals(db.getStatus())) {
            db.setFinishTime(null);
        }

        this.updateById(db);

        // 待验收不改设备状态；完成且无未闭环工单时恢复正常
        if (completed && StringUtils.isNotBlank(db.getEquipId())) {
            long openCount = this.lambdaQuery()
                    .eq(InspPdbRepair::getEquipId, db.getEquipId())
                    .in(InspPdbRepair::getStatus, Arrays.asList("待处理", "维修中", "待验收"))
                    .count();
            if (openCount == 0) {
                InspPdbEquip equipment = equipService.getById(db.getEquipId());
                if (equipment != null && !"停用".equals(equipment.getStatus())) {
                    equipment.setStatus("正常");
                    equipService.updateById(equipment);
                }
            }
        }
        //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
        InspPdbEquip equipForNotify = StringUtils.isNotBlank(db.getEquipId())
                ? equipService.getById(db.getEquipId()) : null;
        notifyService.notifyRepairProgress(
                InspNotifyService.MODULE_PDB,
                db.getEquipName(),
                db.getEquipCode(),
                db.getStatus(),
                db.getHandler(),
                StringUtils.defaultIfBlank(db.getAcceptRemark(), db.getHandleRemark()),
                equipForNotify != null ? equipForNotify.getResponsible() : null,
                equipForNotify != null ? equipForNotify.getRepairContact() : null,
                db.getReporter(),
                db.getHandler(),
                db.getAcceptor()
        );
        //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】巡检消息通知进系统通知-----------
    }
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
