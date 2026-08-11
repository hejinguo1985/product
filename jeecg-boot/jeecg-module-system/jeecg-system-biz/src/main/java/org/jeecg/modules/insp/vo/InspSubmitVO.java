package org.jeecg.modules.insp.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.jeecg.modules.insp.entity.InspRecordItem;

import java.io.Serializable;
import java.util.List;

/**
 * 提交巡检记录 VO
 */
@Data
@Schema(description = "提交巡检记录")
public class InspSubmitVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "设备ID")
    private String equipId;

    @Schema(description = "设备编码（扫码时可只传编码）")
    private String equipCode;

    @Schema(description = "巡检类型:日常巡检/定期保养/故障报修")
    private String inspType;

    @Schema(description = "巡检结果:正常/异常")
    private String result;

    @Schema(description = "异常类型")
    private String exceptionType;

    @Schema(description = "备注说明")
    private String remark;

    @Schema(description = "现场照片")
    private String photos;

    @Schema(description = "巡检位置")
    private String location;

    //update-begin---author:hejg ---date:2026-08-12 for：【设备巡检】通用H5扫码提交-----------
    @Schema(description = "纬度")
    private String gpsLat;

    @Schema(description = "经度")
    private String gpsLng;

    @Schema(description = "定位地址")
    private String gpsAddress;

    @Schema(description = "终端信息")
    private String clientInfo;

    @Schema(description = "巡检人（H5可选，未传则默认扫码巡检）")
    private String inspector;

    @Schema(description = "租户ID（H5公开提交时传入）")
    private String tenantId;
    //update-end---author:hejg ---date:2026-08-12 for：【设备巡检】通用H5扫码提交-----------

    @Schema(description = "检查项明细")
    private List<InspRecordItem> items;
}
