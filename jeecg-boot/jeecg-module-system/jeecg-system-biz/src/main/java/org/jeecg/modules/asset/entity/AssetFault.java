package org.jeecg.modules.asset.entity;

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
 * 一物一码-故障申报
 */
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】故障工单实体-----------
@Data
@TableName("asset_fault")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "一物一码-故障申报")
public class AssetFault implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "设备ID")
    private String equipId;

    @Excel(name = "设备编码", width = 20)
    @Schema(description = "设备编码")
    private String equipCode;

    @Excel(name = "设备名称", width = 25)
    @Schema(description = "设备名称")
    private String equipName;

    @Schema(description = "客户ID")
    private String customerId;

    @Excel(name = "故障类型", width = 15)
    @Schema(description = "故障类型")
    private String faultType;

    @Schema(description = "故障描述")
    private String description;

    @Schema(description = "现场照片")
    private String photos;

    @Excel(name = "状态", width = 10)
    @Schema(description = "状态:待处理/处理中/已完成")
    private String status;

    @Excel(name = "申报人", width = 15)
    @Schema(description = "申报人")
    private String reporter;

    @Schema(description = "申报人用户名")
    private String reporterUsername;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "申报时间")
    private java.util.Date reportTime;

    @Excel(name = "处理人", width = 15)
    @Schema(description = "处理人")
    private String handler;

    @Schema(description = "处理说明")
    private String handleRemark;

    @Schema(description = "处理照片")
    private String handlePhotos;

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

    @TableLogic
    @Schema(description = "删除标志")
    private Integer delFlag;

    @Schema(description = "租户ID")
    private Integer tenantId;
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】故障工单实体-----------
