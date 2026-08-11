package org.jeecg.modules.insp.pdb.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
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
 * 配电箱异常维修工单
 */
@Data
@TableName("insp_pdb_repair")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "配电箱异常维修工单")
//update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
public class InspPdbRepair implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "巡检记录ID")
    private String recordId;

    @Schema(description = "设备ID")
    private String equipId;

    @Excel(name = "设备编码", width = 18)
    @Schema(description = "设备编码")
    private String equipCode;

    @Excel(name = "设备名称", width = 22)
    @Schema(description = "设备名称")
    private String equipName;

    @Excel(name = "异常类型", width = 14)
    @Schema(description = "异常类型")
    private String exceptionType;

    @Excel(name = "问题简述", width = 24)
    @Schema(description = "问题简述")
    private String title;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "现场照片")
    private String photos;

    @Excel(name = "进度", width = 12)
    @Schema(description = "进度:待处理/维修中/待验收/已完成")
    private String status;

    @Excel(name = "上报人", width = 12)
    @Schema(description = "上报人")
    private String reporter;

    @Excel(name = "处理人", width = 12)
    @Schema(description = "处理人")
    private String handler;

    @Schema(description = "处理备注")
    private String handleRemark;

    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------
    @Schema(description = "维修过程照片")
    private String handlePhotos;

    @Schema(description = "验收人")
    private String acceptor;

    @Schema(description = "验收结果:通过/驳回")
    private String acceptResult;

    @Schema(description = "验收说明")
    private String acceptRemark;

    @Schema(description = "验收照片")
    private String acceptPhotos;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "验收时间")
    private java.util.Date acceptTime;
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】对齐草料配电箱巡检-----------

    @Excel(name = "上报时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "上报时间")
    private java.util.Date reportTime;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "完成时间")
    private java.util.Date finishTime;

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

    @Schema(description = "租户ID")
    private Integer tenantId;
}
//update-end---author:hejg ---date:2026-08-12 for：【设备巡检】配电箱独立表-----------
