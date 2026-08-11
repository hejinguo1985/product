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
 * 巡检设备类型
 */
@Data
@TableName("insp_equip_type")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "巡检设备类型")
public class InspEquipType implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    @Excel(name = "类型编码", width = 15)
    @Schema(description = "类型编码")
    private String typeCode;

    @Excel(name = "类型名称", width = 20)
    @Schema(description = "类型名称")
    private String typeName;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "排序")
    private Integer sortNo;

    @Schema(description = "备注")
    private String remark;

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
