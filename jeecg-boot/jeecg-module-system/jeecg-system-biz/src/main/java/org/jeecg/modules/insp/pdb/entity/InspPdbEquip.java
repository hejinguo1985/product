package org.jeecg.modules.insp.pdb.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * 配电箱设备台账
 */
@Data
@TableName("insp_pdb_equip")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "配电箱设备台账")
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public class InspPdbEquip implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    @Excel(name = "设备编码", width = 20)
    @Schema(description = "设备编码/二维码内容")
    private String equipCode;

    @Excel(name = "设备名称", width = 25)
    @Schema(description = "设备名称")
    private String equipName;

    @Excel(name = "配电箱级别", width = 12)
    @Schema(description = "配电箱级别:一级/二级/三级")
    private String pdbGrade;

    @Excel(name = "场所类型", width = 12)
    @Schema(description = "场所类型:建筑工地/车间工厂/住宅小区")
    private String siteType;

    @Excel(name = "安装位置", width = 25)
    @Schema(description = "安装位置")
    private String location;

    @Excel(name = "状态", width = 10)
    @Schema(description = "设备状态:正常/异常/停用")
    private String status;

    @Excel(name = "责任人", width = 15)
    @Schema(description = "责任人")
    private String responsible;

    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
    @Excel(name = "维修联系人", width = 15)
    @Schema(description = "维修负责人/联系人")
    private String repairContact;
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------

    @Excel(name = "电压等级", width = 12)
    @Schema(description = "电压等级")
    private String voltageLevel;

    @Excel(name = "回路数", width = 10)
    @Schema(description = "回路数")
    private Integer circuitCount;

    @Excel(name = "箱体型号", width = 12)
    @Schema(description = "箱体型号")
    private String boxModel;

    @Excel(name = "防护等级", width = 10)
    @Schema(description = "防护等级")
    private String protectLevel;

    @Excel(name = "巡检周期(天)", width = 12)
    @Schema(description = "巡检周期(天)")
    private Integer inspCycleDays;

    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
    @Excel(name = "提前提醒(天)", width = 12)
    @Schema(description = "超期前提醒天数")
    private Integer remindDaysBefore;
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "下次巡检", width = 14, format = "yyyy-MM-dd")
    @Schema(description = "下次巡检日期")
    private java.util.Date nextInspDate;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最近巡检时间")
    private java.util.Date lastInspTime;

    @Schema(description = "最近巡检结果")
    private String lastInspResult;

    @Schema(description = "设备图片(多张,逗号分隔)")
    private String images;

    @Schema(description = "设备图纸/附件(多个,逗号分隔)")
    private String drawings;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "参数信息")
    private String paramsInfo;

    @Schema(description = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private java.util.Date createTime;

    @Schema(description = "更新人")
    private String updateBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private java.util.Date updateTime;

    @Schema(description = "组织编码")
    private String sysOrgCode;

    @TableLogic
    @Schema(description = "删除标志")
    private Integer delFlag;

    @Schema(description = "租户ID")
    private Integer tenantId;
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
