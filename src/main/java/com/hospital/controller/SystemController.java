package com.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.annotation.OperationLog;
import com.hospital.common.result.Result;
import com.hospital.entity.SysPermission;
import com.hospital.entity.SysRole;
import com.hospital.entity.User;
import com.hospital.service.SysPermissionService;
import com.hospital.service.SysRoleService;
import com.hospital.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/system")
@RequiredArgsConstructor
@SaCheckRole("SUPER_ADMIN")
@Tag(name = "系统管理", description = "权限角色管理")
public class SystemController {

    private final SysRoleService sysRoleService;
    private final SysPermissionService sysPermissionService;
    private final UserService userService;

    // ==================== 角色管理 ====================

    @GetMapping("/role/list")
    @Operation(summary = "角色列表")
    public Result<List<SysRole>> roleList() {
        return Result.success(sysRoleService.list());
    }

    @PostMapping("/role")
    @Operation(summary = "新增角色")
    @OperationLog(module = "系统管理", operation = "新增角色")
    public Result<Void> addRole(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return Result.success();
    }

    @PutMapping("/role")
    @Operation(summary = "修改角色")
    @OperationLog(module = "系统管理", operation = "修改角色")
    public Result<Void> updateRole(@RequestBody SysRole role) {
        sysRoleService.updateById(role);
        return Result.success();
    }

    @DeleteMapping("/role/{id}")
    @Operation(summary = "删除角色")
    @OperationLog(module = "系统管理", operation = "删除角色")
    public Result<Void> deleteRole(@PathVariable Long id) {
        sysRoleService.removeById(id);
        return Result.success();
    }

    @GetMapping("/role/{roleId}/permissions")
    @Operation(summary = "获取角色权限")
    public Result<List<Long>> getRolePermissions(@PathVariable Long roleId) {
        return Result.success(sysRoleService.getRolePermissionIds(roleId));
    }

    @PutMapping("/role/{roleId}/permissions")
    @Operation(summary = "分配角色权限")
    @OperationLog(module = "系统管理", operation = "分配角色权限")
    public Result<Void> assignRolePermissions(@PathVariable Long roleId,
                                              @RequestBody List<Long> permissionIds) {
        sysRoleService.assignPermissions(roleId, permissionIds);
        return Result.success();
    }

    // ==================== 权限管理 ====================

    @GetMapping("/permission/tree")
    @Operation(summary = "权限树")
    public Result<List<SysPermission>> permissionTree() {
        return Result.success(sysPermissionService.getPermissionTree());
    }

    @GetMapping("/permission/list")
    @Operation(summary = "权限列表")
    public Result<List<SysPermission>> permissionList() {
        return Result.success(sysPermissionService.list(new LambdaQueryWrapper<SysPermission>()
                .orderByAsc(SysPermission::getSort)));
    }

    @PostMapping("/permission")
    @Operation(summary = "新增权限")
    @OperationLog(module = "系统管理", operation = "新增权限")
    public Result<Void> addPermission(@RequestBody SysPermission permission) {
        sysPermissionService.save(permission);
        return Result.success();
    }

    @PutMapping("/permission")
    @Operation(summary = "修改权限")
    @OperationLog(module = "系统管理", operation = "修改权限")
    public Result<Void> updatePermission(@RequestBody SysPermission permission) {
        sysPermissionService.updateById(permission);
        return Result.success();
    }

    @DeleteMapping("/permission/{id}")
    @Operation(summary = "删除权限")
    @OperationLog(module = "系统管理", operation = "删除权限")
    public Result<Void> deletePermission(@PathVariable Long id) {
        sysPermissionService.removeById(id);
        return Result.success();
    }

    // ==================== 用户角色管理 ====================

    @GetMapping("/user/list")
    @Operation(summary = "用户列表")
    public Result<IPage<User>> userList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username) {
        // 把分页参数封装好
        Page<User> pageParam = new Page<>(pageNum, pageSize);

        // 直接调用 Service 的专用方法，不在这里写 wrapper
        IPage<User> result = userService.getSysUserPage(pageParam, username);
        return Result.success(result);
    }

    @GetMapping("/user/{userId}/roles")
    @Operation(summary = "获取用户角色")
    public Result<List<SysRole>> getUserRoles(@PathVariable Long userId) {
        return Result.success(sysRoleService.getUserRoles(userId));
    }

    @PutMapping("/user/{userId}/roles")
    @Operation(summary = "分配用户角色")
    @OperationLog(module = "系统管理", operation = "分配用户角色")
    public Result<Void> assignUserRoles(@PathVariable Long userId,
                                        @RequestBody List<Long> roleIds) {
        sysRoleService.assignUserRoles(userId, roleIds);
        return Result.success();
    }
}