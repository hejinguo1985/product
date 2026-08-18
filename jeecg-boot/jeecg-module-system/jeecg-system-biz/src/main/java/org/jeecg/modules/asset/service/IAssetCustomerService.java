package org.jeecg.modules.asset.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.asset.entity.AssetCustomer;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】客户Service-----------
public interface IAssetCustomerService extends IService<AssetCustomer> {

    /**
     * 生成客户编码：C + yyyyMMdd + 3位流水号，如 C20260813001（租户内按日递增）
     */
    String generateCustomerCode();

    /**
     * 当前租户内客户编码是否已存在
     */
    boolean existsCustomerCode(String customerCode, String excludeId);
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】客户Service-----------
