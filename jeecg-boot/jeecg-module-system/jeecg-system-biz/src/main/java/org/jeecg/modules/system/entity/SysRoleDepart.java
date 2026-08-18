package org.jeecg.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 角色-部门（自定义数据范围）
 * update-begin---author:hejg ---date:2026-08-12 for：【数据权限】角色自定义部门-----------
 */
@Data
@TableName("sys_role_depart")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class SysRoleDepart implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String roleId;
    private String departId;

    public SysRoleDepart() {
    }

    public SysRoleDepart(String roleId, String departId) {
        this.roleId = roleId;
        this.departId = departId;
    }
}
//update-end---author:hejg ---date:2026-08-12 for：【数据权限】角色自定义部门-----------
