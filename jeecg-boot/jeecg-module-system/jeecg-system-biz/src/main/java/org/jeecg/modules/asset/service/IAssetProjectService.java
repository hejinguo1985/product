package org.jeecg.modules.asset.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.asset.entity.AssetProject;

import java.util.List;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】项目Service-----------
public interface IAssetProjectService extends IService<AssetProject> {
    List<AssetProject> listByCustomerId(String customerId);
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】项目Service-----------
