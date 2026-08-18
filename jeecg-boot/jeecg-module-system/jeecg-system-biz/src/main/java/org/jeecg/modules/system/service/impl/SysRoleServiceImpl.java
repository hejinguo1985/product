package org.jeecg.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.ImportExcelUtil;
import org.jeecg.modules.system.entity.SysRole;
import org.jeecg.modules.system.entity.SysRoleDepart;
import org.jeecg.modules.system.mapper.SysRoleDepartMapper;
import org.jeecg.modules.system.mapper.SysRoleMapper;
import org.jeecg.modules.system.mapper.SysUserMapper;
import org.jeecg.modules.system.service.ISysRoleService;
import org.jeecg.common.util.oConvertUtils;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * <p>
 * 角色表 服务实现类
 * </p>
 *
 * @Author scott
 * @since 2018-12-19
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements ISysRoleService {
    @Autowired
    SysRoleMapper sysRoleMapper;
    @Autowired
    SysUserMapper sysUserMapper;
    //update-begin---author:hejg ---date:2026-08-12 for：【数据权限】角色自定义部门-----------
    @Autowired
    private SysRoleDepartMapper sysRoleDepartMapper;
    //update-end---author:hejg ---date:2026-08-12 for：【数据权限】角色自定义部门-----------

    
    @Override
    public Page<SysRole> listAllSysRole(Page<SysRole> page, SysRole role) {
        return page.setRecords(sysRoleMapper.listAllSysRole(page,role));
    }

    @Override
    public SysRole getRoleNoTenant(String roleCode) {
        return sysRoleMapper.getRoleNoTenant(roleCode);
    }

    @Override
    public Result importExcelCheckRoleCode(MultipartFile file, ImportParams params) throws Exception {
        List<Object> listSysRoles = ExcelImportUtil.importExcel(file.getInputStream(), SysRole.class, params);
        int totalCount = listSysRoles.size();
        List<String> errorStrs = new ArrayList<>();

        // 去除 listSysRoles 中重复的数据
        for (int i = 0; i < listSysRoles.size(); i++) {
            String roleCodeI =((SysRole)listSysRoles.get(i)).getRoleCode();
            for (int j = i + 1; j < listSysRoles.size(); j++) {
                String roleCodeJ =((SysRole)listSysRoles.get(j)).getRoleCode();
                // 发现重复数据
                if (roleCodeI.equals(roleCodeJ)) {
                    errorStrs.add("第 " + (j + 1) + " 行的 roleCode 值：" + roleCodeI + " 已存在，忽略导入");
                    listSysRoles.remove(j);
                    break;
                }
            }
        }
        // 去掉 sql 中的重复数据
        Integer errorLines=0;
        Integer successLines=0;
        List<String> list = ImportExcelUtil.importDateSave(listSysRoles, ISysRoleService.class, errorStrs, CommonConstant.SQL_INDEX_UNIQ_SYS_ROLE_CODE);
         errorLines+=list.size();
         successLines+=(listSysRoles.size()-errorLines);
        return ImportExcelUtil.imporReturnRes(errorLines,successLines,list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRole(String roleid) {
        //1.删除角色和用户关系
        sysRoleMapper.deleteRoleUserRelation(roleid);
        //2.删除角色和权限关系
        sysRoleMapper.deleteRolePermissionRelation(roleid);
        //update-begin---author:hejg ---date:2026-08-12 for：【数据权限】删除角色部门-----------
        sysRoleDepartMapper.delete(new LambdaQueryWrapper<SysRoleDepart>().eq(SysRoleDepart::getRoleId, roleid));
        //update-end---author:hejg ---date:2026-08-12 for：【数据权限】删除角色部门-----------
        //3.删除角色
        this.removeById(roleid);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteBatchRole(String[] roleIds) {
        //1.删除角色和用户关系
        sysUserMapper.deleteBathRoleUserRelation(roleIds);
        //2.删除角色和权限关系
        sysUserMapper.deleteBathRolePermissionRelation(roleIds);
        //update-begin---author:hejg ---date:2026-08-12 for：【数据权限】批量删除角色部门-----------
        sysRoleDepartMapper.delete(new LambdaQueryWrapper<SysRoleDepart>().in(SysRoleDepart::getRoleId, Arrays.asList(roleIds)));
        //update-end---author:hejg ---date:2026-08-12 for：【数据权限】批量删除角色部门-----------
        //3.删除角色
        this.removeByIds(Arrays.asList(roleIds));
        return true;
    }

    @Override
    public Long getRoleCountByTenantId(String id, Integer tenantId) {
        return sysRoleMapper.getRoleCountByTenantId(id,tenantId);
    }

    @Override
    public void checkAdminRoleRejectDel(String ids) {
        LambdaQueryWrapper<SysRole> query = new  LambdaQueryWrapper<>();
        query.in(SysRole::getId,Arrays.asList(ids.split(SymbolConstant.COMMA)));
        query.eq(SysRole::getRoleCode,"admin");
        Long adminRoleCount = sysRoleMapper.selectCount(query);
        if(adminRoleCount>0){
            throw new JeecgBootException("admin角色，不允许删除！");
        }
    }

    //update-begin---author:hejg ---date:2026-08-12 for：【数据权限】角色自定义部门-----------
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRoleDepart(String roleId, String departIds) {
        sysRoleDepartMapper.delete(new LambdaQueryWrapper<SysRoleDepart>().eq(SysRoleDepart::getRoleId, roleId));
        if (oConvertUtils.isEmpty(departIds) || oConvertUtils.isEmpty(roleId)) {
            return;
        }
        for (String departId : departIds.split(SymbolConstant.COMMA)) {
            if (oConvertUtils.isNotEmpty(departId)) {
                sysRoleDepartMapper.insert(new SysRoleDepart(roleId, departId.trim()));
            }
        }
    }

    @Override
    public List<String> queryRoleDepartIds(String roleId) {
        if (oConvertUtils.isEmpty(roleId)) {
            return new ArrayList<>();
        }
        List<SysRoleDepart> list = sysRoleDepartMapper.selectList(
                new LambdaQueryWrapper<SysRoleDepart>().eq(SysRoleDepart::getRoleId, roleId));
        List<String> ids = new ArrayList<>();
        if (list != null) {
            for (SysRoleDepart item : list) {
                ids.add(item.getDepartId());
            }
        }
        return ids;
    }
    //update-end---author:hejg ---date:2026-08-12 for：【数据权限】角色自定义部门-----------
}
