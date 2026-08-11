package org.jeecg.modules.insp.entity;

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
 * 巡检记录
 */
@Data
@TableName("insp_record")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "巡检记录")
public class InspRecord implements Serializable {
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

    @Schema(description = "设备类型ID")
    private String typeId;

    @Excel(name = "设备类型", width = 15)
    @Schema(description = "设备类型名称")
    private String typeName;

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】对照草料补充巡检类型与异常类型-----------
    @Excel(name = "巡检类型", width = 12)
    @Schema(description = "巡检类型:日常巡检/定期保养/故障报修")
    private String inspType;

    @Excel(name = "巡检结果", width = 10)
    @Schema(description = "巡检结果:正常/异常")
    private String result;

    @Excel(name = "异常类型", width = 14)
    @Schema(description = "异常类型")
    private String exceptionType;
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】对照草料补充巡检类型与异常类型-----------

    @Excel(name = "巡检人", width = 15)
    @Schema(description = "巡检人")
    private String inspector;

    @Excel(name = "巡检时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "巡检时间")
    private java.util.Date inspTime;

    @Schema(description = "巡检位置")
    private String location;

    @Schema(description = "备注说明")
    private String remark;

    @Schema(description = "现场照片")
    private String photos;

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

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】多租户-----------
    @Schema(description = "租户ID")
    private Integer tenantId;
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】多租户-----------
}
