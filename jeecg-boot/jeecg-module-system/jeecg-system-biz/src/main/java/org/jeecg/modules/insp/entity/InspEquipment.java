package org.jeecg.modules.insp.entity;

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
 * 巡检设备台账
 */
@Data
@TableName("insp_equipment")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "巡检设备台账")
public class InspEquipment implements Serializable {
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

    @Schema(description = "设备类型ID")
    private String typeId;

    @Excel(name = "设备类型", width = 15)
    @Schema(description = "设备类型名称")
    private String typeName;

    @Excel(name = "安装位置", width = 25)
    @Schema(description = "安装位置")
    private String location;

    @Excel(name = "状态", width = 10)
    @Schema(description = "设备状态:正常/异常/停用")
    private String status;

    @Excel(name = "责任人", width = 15)
    @Schema(description = "责任人")
    private String responsible;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最近巡检时间")
    private java.util.Date lastInspTime;

    @Schema(description = "最近巡检结果")
    private String lastInspResult;

    @Schema(description = "备注")
    private String remark;

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】图片图纸与参数信息-----------
    @Schema(description = "设备图片(多张,逗号分隔)")
    private String images;

    @Schema(description = "设备图纸/附件(多个,逗号分隔)")
    private String drawings;

    @Schema(description = "参数信息")
    private String paramsInfo;
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】图片图纸与参数信息-----------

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

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】多租户-----------
    @Schema(description = "租户ID")
    private Integer tenantId;
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】多租户-----------
}
