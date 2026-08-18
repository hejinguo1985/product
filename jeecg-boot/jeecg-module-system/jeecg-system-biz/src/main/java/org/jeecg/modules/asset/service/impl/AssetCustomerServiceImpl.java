package org.jeecg.modules.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.asset.entity.AssetCustomer;
import org.jeecg.modules.asset.mapper.AssetCustomerMapper;
import org.jeecg.modules.asset.service.IAssetCustomerService;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】客户Service实现-----------
@Service
public class AssetCustomerServiceImpl extends ServiceImpl<AssetCustomerMapper, AssetCustomer> implements IAssetCustomerService {

    /** 客户编码：C + 年月日 + 3位流水，例 C20260813001 */
    private static final String CODE_PREFIX = "C";

    @Override
    public synchronized String generateCustomerCode() {
        String dayPrefix = CODE_PREFIX + new SimpleDateFormat("yyyyMMdd").format(new Date());
        AssetCustomer last = this.getOne(new LambdaQueryWrapper<AssetCustomer>()
                .likeRight(AssetCustomer::getCustomerCode, dayPrefix)
                .orderByDesc(AssetCustomer::getCustomerCode)
                .last("limit 1"), false);
        int seq = 1;
        if (last != null && StringUtils.isNotBlank(last.getCustomerCode())
                && last.getCustomerCode().length() >= dayPrefix.length() + 3) {
            String tail = last.getCustomerCode().substring(dayPrefix.length());
            if (tail.matches("\\d+")) {
                seq = Integer.parseInt(tail) + 1;
            }
        }
        if (seq > 999) {
            // 单日超过999时追加时间戳后缀，避免冲突
            return dayPrefix + String.format("%03d", 999) + "-" + (System.currentTimeMillis() % 10000);
        }
        String code = dayPrefix + String.format("%03d", seq);
        // 极端并发下再兜底一次
        int guard = 0;
        while (existsCustomerCode(code, null) && guard < 50) {
            seq++;
            code = dayPrefix + String.format("%03d", seq);
            guard++;
        }
        return code;
    }

    @Override
    public boolean existsCustomerCode(String customerCode, String excludeId) {
        if (StringUtils.isBlank(customerCode)) {
            return false;
        }
        LambdaQueryWrapper<AssetCustomer> q = new LambdaQueryWrapper<AssetCustomer>()
                .eq(AssetCustomer::getCustomerCode, customerCode.trim());
        if (StringUtils.isNotBlank(excludeId)) {
            q.ne(AssetCustomer::getId, excludeId);
        }
        return this.count(q) > 0;
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】客户Service实现-----------
