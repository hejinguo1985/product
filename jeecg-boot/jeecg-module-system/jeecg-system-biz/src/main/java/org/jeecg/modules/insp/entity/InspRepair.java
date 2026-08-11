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
 * 设备异常维修工单
 */
@Data
@TableName("insp_repair")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "设备异常维修工单")
public class InspRepair implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String recordId;
    private String equipId;

    @Excel(name = "设备编码", width = 18)
    private String equipCode;

    @Excel(name = "设备名称", width = 22)
    private String equipName;

    @Excel(name = "设备类型", width = 14)
    private String typeName;

    @Excel(name = "异常类型", width = 14)
    private String exceptionType;

    @Excel(name = "问题简述", width = 24)
    private String title;

    private String description;
    private String photos;

    @Excel(name = "进度", width = 12)
    private String status;

    @Excel(name = "上报人", width = 12)
    private String reporter;

    @Excel(name = "处理人", width = 12)
    private String handler;

    private String handleRemark;

    @Excel(name = "上报时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private java.util.Date reportTime;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private java.util.Date finishTime;

    private String createBy;
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private java.util.Date createTime;
    private String updateBy;
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private java.util.Date updateTime;
    private String sysOrgCode;
    private Integer tenantId;
}
