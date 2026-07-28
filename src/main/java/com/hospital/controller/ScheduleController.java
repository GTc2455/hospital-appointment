package com.hospital.controller;

import com.hospital.common.result.Result;
import com.hospital.dto.ScheduleDTO;
import com.hospital.entity.Schedule;
import com.hospital.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/schedule")
@RequiredArgsConstructor
@Tag(name = "排班管理", description = "排班相关接口")
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping("/available")
    @Operation(summary = "查询可预约排班")
    public Result<List<Schedule>> getAvailable(
            @Parameter(description = "科室ID") @RequestParam(required = false) Long departmentId,
            @Parameter(description = "医生ID") @RequestParam(required = false) Long doctorId,
            @Parameter(description = "开始日期") @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(scheduleService.getAvailableSchedules(departmentId, doctorId, startDate, endDate));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取排班详情")
    public Result<Schedule> getById(@PathVariable Long id) {
        return Result.success(scheduleService.getById(id));
    }
}