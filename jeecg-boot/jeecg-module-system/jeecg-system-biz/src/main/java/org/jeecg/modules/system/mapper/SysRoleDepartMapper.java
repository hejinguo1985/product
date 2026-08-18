package org.jeecg.modules.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.system.entity.SysRoleDepart;

/**
 * 角色-部门（自定义数据范围）
 */
@Mapper
public interface SysRoleDepartMapper extends BaseMapper<SysRoleDepart> {
}