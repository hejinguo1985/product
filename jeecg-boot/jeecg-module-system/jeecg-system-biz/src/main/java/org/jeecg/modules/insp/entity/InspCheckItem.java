package org.jeecg.modules.insp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * 巡检检查项
 */
@Data
@TableName("insp_check_item")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "巡检检查项")
public class InspCheckItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "设备类型ID")
    private String typeId;

    @Schema(description = "检查项名称")
    private String itemName;

    @Schema(description = "控件类型:radio/text")
    private String itemType;

    @Schema(description = "选项，逗号分隔")
    private String options;

    @Schema(description = "是否必填")
    private Integer required;

    @Schema(description = "排序")
    private Integer sortNo;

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

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】多租户-----------
    @Schema(description = "租户ID")
    private Integer tenantId;
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】多租户-----------
}
