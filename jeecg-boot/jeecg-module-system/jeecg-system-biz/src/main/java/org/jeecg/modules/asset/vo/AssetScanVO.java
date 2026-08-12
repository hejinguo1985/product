package org.jeecg.modules.asset.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.jeecg.modules.asset.entity.AssetEquipField;
import org.jeecg.modules.asset.entity.AssetEquipment;

import java.io.Serializable;
import java.util.List;

/**
 * 一物一码-扫码详情返回
 */
//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】扫码详情VO-----------
@Data
@Schema(description = "一物一码扫码详情")
public class AssetScanVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "设备档案")
    private AssetEquipment equipment;

    @Schema(description = "型号字段定义(已按角色过滤)")
    private List<AssetEquipField> fields;

    @Schema(description = "是否工程师(系统用户且非客户联系人)")
    private Boolean isEngineer;

    @Schema(description = "是否客户联系人(username匹配联系人)")
    private Boolean isCustomerContact;

    @Schema(description = "当前用户是否可查看图纸")
    private Boolean canViewDrawing;
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】扫码详情VO-----------
