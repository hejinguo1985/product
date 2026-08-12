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
 * 一物一码-设备台账
 */
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备台账实体-----------
@Data
@TableName("asset_equipment")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "一物一码-设备台账")
public class AssetEquipment implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;

    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备导入导出Excel列-----------
    @Excel(name = "设备编码", width = 20, orderNum = "1")
    @Schema(description = "设备编码/一物一码")
    private String equipCode;

    @Excel(name = "设备名称", width = 25, orderNum = "2")
    @Schema(description = "设备名称")
    private String equipName;

    @Schema(description = "型号ID")
    private String typeId;

    @Excel(name = "型号名称", width = 15, orderNum = "3")
    @Schema(description = "型号名称")
    private String typeName;

    @Schema(description = "客户ID")
    private String customerId;

    @Excel(name = "客户名称", width = 20, orderNum = "4")
    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "项目ID")
    private String projectId;

    @Excel(name = "项目名称", width = 20, orderNum = "5")
    @Schema(description = "项目名称")
    private String projectName;

    @Excel(name = "出厂序列号", width = 20, orderNum = "6")
    @Schema(description = "出厂序列号")
    private String serialNo;

    @Excel(name = "规格型号", width = 15, orderNum = "7")
    @Schema(description = "规格型号")
    private String modelSpec;

    @Excel(name = "安装位置", width = 25, orderNum = "8")
    @Schema(description = "安装位置")
    private String location;

    @Excel(name = "责任人", width = 15, orderNum = "9")
    @Schema(description = "厂内责任人")
    private String responsible;

    @Excel(name = "状态", width = 10, orderNum = "10")
    @Schema(description = "状态:正常/异常/停用")
    private String status;

    @Excel(name = "动态参数JSON", width = 30, orderNum = "11")
    @Schema(description = "动态参数JSON")
    private String paramsJson;

    @Schema(description = "设备图片(多张,逗号分隔)")
    private String images;

    @Schema(description = "图纸资料(多个,逗号分隔)")
    private String drawings;

    @Excel(name = "客户可看图纸", width = 12, orderNum = "12", replace = {"是_1", "否_0"})
    @Schema(description = "客户是否可看图纸")
    private Integer customerCanViewDrawing;

    @Excel(name = "备注", width = 25, orderNum = "13")
    @Schema(description = "备注")
    private String remark;
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备导入导出Excel列-----------

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最近服务时间")
    private java.util.Date lastServiceTime;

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
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备台账实体-----------
