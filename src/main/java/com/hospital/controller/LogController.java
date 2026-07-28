package com.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.result.Result;
import com.hospital.entity.SysLog;
import com.hospital.entity.SysLoginLog;
import com.hospital.mapper.SysLoginLogMapper;
import com.hospital.service.SysLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/log")
@RequiredArgsConstructor
@SaCheckRole(value = {"ADMIN", "SUPER_ADMIN"}, mode = SaMode.OR)
@Tag(name = "日志管理", description = "系统日志查询")
public class LogController {

    private final SysLogService sysLogService;
    private final SysLoginLogMapper sysLoginLogMapper;

    @GetMapping("/operation")
    @Operation(summary = "操作日志列表")
    public Result<IPage<SysLog>> operationLogs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status) {
        return Result.success(sysLogService.pageLog(pageNum, pageSize, module, username, status));
    }

    @GetMapping("/login")
    @Operation(summary = "登录日志列表")
    public Result<IPage<SysLoginLog>> loginLogs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String username) {
        Page<SysLoginLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysLoginLog> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            wrapper.like(SysLoginLog::getUsername, username);
        }
        wrapper.orderByDesc(SysLoginLog::getLoginTime);
        return Result.success(sysLoginLogMapper.selectPage(page, wrapper));
    }

    @DeleteMapping("/operation/clean")
    @Operation(summary = "清理操作日志")
    public Result<Void> cleanOperationLog(@RequestParam(defaultValue = "30") Integer days) {
        sysLogService.cleanLog(days);
        return Result.success();
    }

    @GetMapping("/operation/{id}")
    @Operation(summary = "日志详情")
    public Result<SysLog> logDetail(@PathVariable Long id) {
        return Result.success(sysLogService.getById(id));
    }
}