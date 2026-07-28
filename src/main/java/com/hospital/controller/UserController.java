package com.hospital.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.hospital.common.result.Result;
import com.hospital.entity.User;
import com.hospital.service.AvatarService;
import com.hospital.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户信息相关接口")
public class UserController {

    private final UserService userService;
    private final AvatarService avatarService;


    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息")
    public Result<User> getCurrentUser() {
        return Result.success(userService.getCurrentUser());
    }

    @PutMapping("/info")
    @Operation(summary = "更新用户信息")
    public Result<Void> updateUserInfo(@RequestBody User user) {
        user.setPassword(null); // 不允许通过此接口修改密码
        user.setRole(null); // 不允许修改角色
        userService.updateById(user);
        return Result.success();
    }

    @PostMapping("/avatar")
    @Operation(summary = "上传头像")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = StpUtil.getLoginIdAsLong();
        User currentUser = userService.getById(userId);

        // 上传新头像
        String newAvatarUrl = avatarService.uploadAvatar(file);

        // 更新用户头像
        User update = new User();
        update.setId(userId);
        update.setAvatar(newAvatarUrl);
        userService.updateById(update);

        // 删除旧头像
        avatarService.deleteAvatar(currentUser.getAvatar());

        return Result.success(newAvatarUrl);
    }

    @PutMapping("/password")
    @Operation(summary = "修改密码")
    public Result<Void> updatePassword(@RequestParam String oldPassword,
                                       @RequestParam String newPassword) {
        userService.updatePassword(oldPassword, newPassword);
        return Result.success();
    }
}