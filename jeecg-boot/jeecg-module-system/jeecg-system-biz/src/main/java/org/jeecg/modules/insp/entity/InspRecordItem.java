package org.jeecg.modules.insp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 巡检记录明细
 */
@Data
@TableName("insp_record_item")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "巡检记录明细")
public class InspRecordItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "巡检记录ID")
    private String recordId;

    @Schema(description = "检查项ID")
    private String itemId;

    @Schema(description = "检查项名称")
    private String itemName;

    @Schema(description = "检查结果值")
    private String itemValue;

    @Schema(description = "说明")
    private String remark;

    //update-begin---author:hejg ---date:2026-08-10 for：【设备巡检】多租户-----------
    @Schema(description = "租户ID")
    private Integer tenantId;
    //update-end---author:hejg ---date:2026-08-10 for：【设备巡检】多租户-----------
}
