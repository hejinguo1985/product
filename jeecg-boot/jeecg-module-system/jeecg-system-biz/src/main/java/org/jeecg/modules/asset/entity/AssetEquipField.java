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
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * 一物一码-型号参数定义
 */
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】型号参数字段实体-----------
@Data
@TableName("asset_equip_field")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "一物一码-型号参数定义")
public class AssetEquipField implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "型号ID")
    private String typeId;

    @Schema(description = "字段编码")
    private String fieldCode;

    @Schema(description = "字段名称")
    private String fieldName;

    @Schema(description = "字段类型:text/number/date/select/textarea")
    private String fieldType;

    @Schema(description = "下拉选项逗号分隔")
    private String options;

    @Schema(description = "是否必填")
    private Integer required;

    @Schema(description = "扫码是否展示")
    private Integer scanShow;

    @Schema(description = "客户是否可见")
    private Integer customerShow;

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

    @TableLogic
    @Schema(description = "删除标志")
    private Integer delFlag;

    @Schema(description = "租户ID")
    private Integer tenantId;
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】型号参数字段实体-----------
