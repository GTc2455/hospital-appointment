package com.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {

    /**
     * 查询用户角色
     */
    List<SysRole> getUserRoles(Long userId);

    /**
     * 查询用户角色ID列表
     */
    List<Long> getUserRoleIds(Long userId);

    /**
     * 分配角色权限
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);

    /**
     * 分配用户角色
     */
    void assignUserRoles(Long userId, List<Long> roleIds);

    /**
     * 查询角色权限ID列表
     */
    List<Long> getRolePermissionIds(Long roleId);
}