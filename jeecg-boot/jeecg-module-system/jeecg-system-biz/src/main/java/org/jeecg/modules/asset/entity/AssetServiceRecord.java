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
 * 一物一码-现场服务记录
 */
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】现场服务记录实体-----------
@Data
@TableName("asset_service_record")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "一物一码-现场服务记录")
public class AssetServiceRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】服务关联故障工单-----------
    @Schema(description = "关联故障工单ID")
    private String faultId;
    //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】服务关联故障工单-----------

    @Schema(description = "设备ID")
    private String equipId;

    @Excel(name = "设备编码", width = 20)
    @Schema(description = "设备编码")
    private String equipCode;

    @Excel(name = "设备名称", width = 25)
    @Schema(description = "设备名称")
    private String equipName;

    @Excel(name = "服务类型", width = 15)
    @Schema(description = "服务类型:现场检查/维修保养")
    private String serviceType;

    @Excel(name = "结果", width = 10)
    @Schema(description = "结果:正常/异常")
    private String result;

    @Schema(description = "服务说明")
    private String description;

    @Schema(description = "现场照片")
    private String photos;

    @Excel(name = "工程师", width = 15)
    @Schema(description = "工程师")
    private String engineer;

    @Schema(description = "工程师用户名")
    private String engineerUsername;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "服务时间")
    private java.util.Date serviceTime;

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
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】现场服务记录实体-----------
