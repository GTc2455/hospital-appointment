package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.SysPermission;
import com.hospital.mapper.SysPermissionMapper;
import com.hospital.service.SysPermissionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission>
        implements SysPermissionService {

    @Override
    public List<SysPermission> getUserPermissions(Long userId) {
        return baseMapper.selectPermissionsByUserId(userId);
    }

    @Override
    public List<SysPermission> getPermissionTree() {
        List<SysPermission> all = this.list(new LambdaQueryWrapper<SysPermission>()
                .eq(SysPermission::getStatus, 1)
                .orderByAsc(SysPermission::getSort));
        return buildTree(all, 0L);
    }

    @Override
    public List<String> getUserPermissionCodes(Long userId) {
        List<SysPermission> permissions = getUserPermissions(userId);
        return permissions.stream()
                .map(SysPermission::getPermCode)
                .collect(Collectors.toList());
    }

    private List<SysPermission> buildTree(List<SysPermission> all, Long parentId) {
        List<SysPermission> tree = new ArrayList<>();
        for (SysPermission permission : all) {
            if (parentId.equals(permission.getParentId())) {
                permission.setChildren(buildTree(all, permission.getId()));
                tree.add(permission);
            }
        }
        return tree;
    }
}