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
 * 一物一码-产品型号
 */
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】产品型号实体-----------
@Data
@TableName("asset_equip_type")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "一物一码-产品型号")
public class AssetEquipType implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    @Excel(name = "型号编码", width = 20)
    @Schema(description = "型号编码")
    private String typeCode;

    @Excel(name = "型号名称", width = 25)
    @Schema(description = "产品型号/类型名称")
    private String typeName;

    @Schema(description = "备注")
    private String remark;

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

    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】型号部门数据权限-----------
    @Schema(description = "所属部门编码")
    private String sysOrgCode;
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】型号部门数据权限-----------
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】产品型号实体-----------
