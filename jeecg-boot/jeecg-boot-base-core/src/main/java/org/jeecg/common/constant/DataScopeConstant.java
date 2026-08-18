package org.jeecg.common.constant;

/**
 * 若依风格角色数据范围
 * update-begin---author:hejg ---date:2026-08-12 for：【数据权限】角色数据范围常量-----------
 */
public interface DataScopeConstant {
    /** 全部数据权限 */
    String DATA_SCOPE_ALL = "1";
    /** 自定义数据权限 */
    String DATA_SCOPE_CUSTOM = "2";
    /** 本部门数据权限 */
    String DATA_SCOPE_DEPT = "3";
    /** 本部门及以下数据权限 */
    String DATA_SCOPE_DEPT_AND_CHILD = "4";
    /** 仅本人数据权限 */
    String DATA_SCOPE_SELF = "5";
}
//update-end---author:hejg ---date:2026-08-12 for：【数据权限】角色数据范围常量-----------
