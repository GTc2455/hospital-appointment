package com.hospital.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hospital.common.result.Result;
import com.hospital.entity.Appointment;
import com.hospital.entity.VisitFollowUp;
import com.hospital.service.UserService;
import com.hospital.service.VisitFollowUpService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/admin/follow-up")
@RequiredArgsConstructor
@Tag(name = "管理端-回访管理", description = "回访记录管理接口")
public class AdminFollowUpController {

    private final VisitFollowUpService visitFollowUpService;

    private final UserService userService;

    @GetMapping("/page")
    @Operation(summary = "回访记录分页")
    public Result<IPage<VisitFollowUp>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Integer connectStatus) {
        return Result.success(visitFollowUpService.pageFollowUp(pageNum, pageSize, doctorId, connectStatus));
    }

    @GetMapping("/pending")
    @Operation(summary = "待回访列表", description = "查询已就诊但未回访的预约")
    public Result<IPage<Appointment>> pending(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(visitFollowUpService.pagePendingFollowUp(pageNum, pageSize, startDate, endDate));
    }

    @PostMapping
    @Operation(summary = "新增/保存回访记录")
    public Result<Boolean> save(@RequestBody VisitFollowUp visitFollowUp) {

        Long adminId = StpUtil.getLoginIdAsLong();
        // 自动设置回访人
        visitFollowUp.setAdminId(adminId);

        visitFollowUp.setAdminName(userService.getById(adminId).getRealName());


        // 如果有 adminName 也可以在这里查出来设置，或者前端传
        return Result.success(visitFollowUpService.saveOrUpdate(visitFollowUp));
    }

    @GetMapping("/{id}")
    @Operation(summary = "回访详情")
    public Result<VisitFollowUp> getById(@PathVariable Long id) {
        return Result.success(visitFollowUpService.getById(id));
    }
}
