package com.hospital.config;

import cn.dev33.satoken.stp.StpInterface;
import com.hospital.entity.SysPermission;
import com.hospital.entity.SysRole;
import com.hospital.entity.User;
import com.hospital.service.SysPermissionService;
import com.hospital.service.SysRoleService;
import com.hospital.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Sa-Token 权限认证接口实现
 */
@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final UserService userService;

    private final SysRoleService sysRoleService;
    private final SysPermissionService sysPermissionService;

    /**
     * 获取权限列表（本系统暂不使用细粒度权限，返回空即可）
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        Long userId = Long.parseLong(loginId.toString());
        List<SysPermission> permissions = sysPermissionService.getUserPermissions(userId);
        return permissions.stream()
                .map(SysPermission::getPermCode)
                .collect(Collectors.toList());
    }
    /**
     * 获取角色列表
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Long userId = Long.parseLong(loginId.toString());
        List<SysRole> roles = sysRoleService.getUserRoles(userId);
        return roles.stream()
                .map(SysRole::getRoleCode)
                .collect(Collectors.toList());
    }
}