package com.hospital.controller;

import com.hospital.common.result.Result;
import com.hospital.entity.Department;
import com.hospital.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/department")
@RequiredArgsConstructor
@Tag(name = "科室管理", description = "科室相关接口")
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping("/list")
    @Operation(summary = "获取科室列表")
    public Result<List<Department>> list() {
        return Result.success(departmentService.listEnabled());
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取科室详情")
    public Result<Department> getById(@PathVariable Long id) {
        return Result.success(departmentService.getById(id));
    }
}