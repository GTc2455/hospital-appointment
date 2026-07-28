package com.hospital.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hospital.common.result.Result;
import com.hospital.entity.Doctor;
import com.hospital.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/doctor")
@RequiredArgsConstructor
@Tag(name = "医生管理", description = "医生相关接口")
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping("/list")
    @Operation(summary = "分页查询医生列表")
    public Result<IPage<Doctor>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "科室ID") @RequestParam(required = false) Long departmentId,
            @Parameter(description = "医生姓名") @RequestParam(required = false) String name) {
        return Result.success(doctorService.pageDoctor(pageNum, pageSize, departmentId, name));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取医生详情")
    public Result<Doctor> getById(@PathVariable Long id) {
        return Result.success(doctorService.getDoctorDetail(id));
    }
}