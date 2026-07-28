package com.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.hospital.common.result.Result;
import com.hospital.dto.OverviewVO;
import com.hospital.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/admin/statistics")
@RequiredArgsConstructor
@SaCheckRole(value = {"ADMIN", "SUPER_ADMIN"}, mode = SaMode.OR)
@Tag(name = "统计分析", description = "数据统计分析")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/overview")
    @Operation(summary = "数据概览")
    public Result<OverviewVO> overview() {
        return Result.success(statisticsService.getOverview());
    }

    @GetMapping("/appointment")
    @Operation(summary = "预约统计")
    public Result<Map<String, Object>> appointmentStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30).toString();
        }
        if (endDate == null) {
            endDate = LocalDate.now().toString();
        }
        return Result.success(statisticsService.getAppointmentStats(startDate, endDate));
    }

    @GetMapping("/income")
    @Operation(summary = "收入统计")
    public Result<Map<String, Object>> incomeStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30).toString();
        }
        if (endDate == null) {
            endDate = LocalDate.now().toString();
        }
        return Result.success(statisticsService.getIncomeStats(startDate, endDate));
    }

    @GetMapping("/dept")
    @Operation(summary = "科室统计")
    public Result<Map<String, Object>> deptStats() {
        return Result.success(statisticsService.getDeptStats());
    }

    @GetMapping("/doctor")
    @Operation(summary = "医生统计")
    public Result<Map<String, Object>> doctorStats() {
        return Result.success(statisticsService.getDoctorStats());
    }
}