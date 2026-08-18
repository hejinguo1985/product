package org.jeecg.modules.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.asset.entity.AssetCustomerContact;
import org.jeecg.modules.asset.mapper.AssetCustomerContactMapper;
import org.jeecg.modules.asset.service.IAssetCustomerContactService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】客户联系人Service实现-----------
@Service
public class AssetCustomerContactServiceImpl extends ServiceImpl<AssetCustomerContactMapper, AssetCustomerContact>
        implements IAssetCustomerContactService {

    @Override
    public List<AssetCustomerContact> listByCustomerId(String customerId) {
        if (StringUtils.isBlank(customerId)) {
            return Collections.emptyList();
        }
        return this.list(new LambdaQueryWrapper<AssetCustomerContact>()
                .eq(AssetCustomerContact::getCustomerId, customerId)
                .orderByDesc(AssetCustomerContact::getIsPrimary)
                .orderByAsc(AssetCustomerContact::getCreateTime));
    }

    @Override
    public boolean existsByUsername(String username) {
        if (StringUtils.isBlank(username)) {
            return false;
        }
        return this.count(new LambdaQueryWrapper<AssetCustomerContact>()
                .eq(AssetCustomerContact::getUsername, username)) > 0;
    }

    //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】按账号查联系人-----------
    @Override
    public AssetCustomerContact getByUsername(String username) {
        if (StringUtils.isBlank(username)) {
            return null;
        }
        return this.getOne(new LambdaQueryWrapper<AssetCustomerContact>()
                .eq(AssetCustomerContact::getUsername, username)
                .last("LIMIT 1"), false);
    }
    //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】按账号查联系人-----------
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】客户联系人Service实现-----------
