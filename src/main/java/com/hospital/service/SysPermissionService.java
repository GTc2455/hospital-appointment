package com.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.SysPermission;

import java.util.List;

public interface SysPermissionService extends IService<SysPermission> {

    /**
     * 查询用户权限
     */
    List<SysPermission> getUserPermissions(Long userId);

    /**
     * 查询权限树
     */
    List<SysPermission> getPermissionTree();

    /**
     * 查询用户权限编码列表
     */
    List<String> getUserPermissionCodes(Long userId);
}