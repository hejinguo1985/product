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
 * 一物一码-项目
 */
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】项目实体-----------
@Data
@TableName("asset_project")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "一物一码-项目")
public class AssetProject implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    @Schema(description = "所属客户")
    private String customerId;

    @Excel(name = "项目编码", width = 20)
    @Schema(description = "项目编码")
    private String projectCode;

    @Excel(name = "项目名称", width = 25)
    @Schema(description = "项目名称")
    private String projectName;

    @Excel(name = "工地地址", width = 30)
    @Schema(description = "项目/工地地址")
    private String siteAddress;

    @Schema(description = "备注")
    private String remark;

    @Excel(name = "状态", width = 10)
    @Schema(description = "状态")
    private String status;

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
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】项目实体-----------
