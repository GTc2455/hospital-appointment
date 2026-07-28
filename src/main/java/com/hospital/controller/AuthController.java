package com.hospital.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.hospital.common.result.Result;
import com.hospital.dto.DoctorRegisterDTO;
import com.hospital.dto.LoginDTO;
import com.hospital.dto.RegisterDTO;
import com.hospital.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "认证管理", description = "登录注册相关接口")
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO loginDTO) {
        return Result.success(userService.login(loginDTO));
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        userService.register(registerDTO);
        return Result.success();
    }

    @PostMapping("/doctor/register")
    @Operation(summary = "医生注册")
    public Result<Void> registerDoctor(@Valid @RequestBody DoctorRegisterDTO registerDTO) {
        userService.registerDoctor(registerDTO);
        return Result.success();
    }

    @PostMapping("/logout")
    @Operation(summary = "退出登录")
    public Result<Void> logout() {
        StpUtil.logout();
        return Result.success();
    }

    @GetMapping("/check")
    @Operation(summary = "检查登录状态")
    public Result<Boolean> checkLogin() {
        return Result.success(StpUtil.isLogin());
    }
}