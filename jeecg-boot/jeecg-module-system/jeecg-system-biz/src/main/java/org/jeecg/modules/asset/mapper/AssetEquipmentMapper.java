package org.jeecg.modules.asset.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.asset.entity.AssetEquipment;

//update-begin---author:hejg ---date:2026-08-12 for：【一物一码】设备台账Mapper-----------
public interface AssetEquipmentMapper extends BaseMapper<AssetEquipment> {

    //update-begin---author:hejg ---date:2026-08-12 for：【一物一码】扫码忽略租户查设备-----------
    @InterceptorIgnore(tenantLine = "true")
    @Select("SELECT * FROM asset_equipment WHERE equip_code = #{equipCode} AND del_flag = 0 ORDER BY create_time DESC LIMIT 1")
    AssetEquipment getByEquipCodeIgnoreTenant(@Param("equipCode") String equipCode);

    @InterceptorIgnore(tenantLine = "true")
    @Select("SELECT * FROM asset_equipment WHERE id = #{id} AND del_flag = 0 LIMIT 1")
    AssetEquipment getByIdIgnoreTenant(@Param("id") String id);
    //update-end---author:hejg ---date:2026-08-12 for：【一物一码】扫码忽略租户查设备-----------
}
//update-end---author:hejg ---date:2026-08-12 for：【一物一码】设备台账Mapper-----------
