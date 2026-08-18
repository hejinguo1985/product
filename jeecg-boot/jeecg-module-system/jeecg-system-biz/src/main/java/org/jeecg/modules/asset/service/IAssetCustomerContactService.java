package org.jeecg.modules.asset.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.asset.entity.AssetCustomerContact;

import java.util.List;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】客户联系人Service-----------
public interface IAssetCustomerContactService extends IService<AssetCustomerContact> {
    List<AssetCustomerContact> listByCustomerId(String customerId);

    boolean existsByUsername(String username);

    //update-begin---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】按账号查联系人-----------
    AssetCustomerContact getByUsername(String username);
    //update-end---author:hejg ---date:2026-08-17 for：【一物一码-工作台闭环】按账号查联系人-----------
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】客户联系人Service-----------
