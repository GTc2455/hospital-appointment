package com.hospital.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hospital.common.result.Result;
import com.hospital.dto.EvaluationDTO;
import com.hospital.entity.Evaluation;
import com.hospital.service.EvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/evaluation")
@RequiredArgsConstructor
@Tag(name = "评价管理", description = "就诊评价相关接口")
public class EvaluationController {

    private final EvaluationService evaluationService;

    @PostMapping
    @Operation(summary = "提交评价")
    public Result<Void> submit(@Valid @RequestBody EvaluationDTO dto) {
        evaluationService.submitEvaluation(dto);
        return Result.success();
    }

    @GetMapping("/list")
    @Operation(summary = "评价列表（公开）")
    public Result<IPage<Evaluation>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "医生ID") @RequestParam(required = false) Long doctorId,
            @Parameter(description = "科室ID") @RequestParam(required = false) Long deptId) {
        return Result.success(evaluationService.pageEvaluation(pageNum, pageSize, doctorId, deptId));
    }

    @GetMapping("/doctor/{doctorId}/stats")
    @Operation(summary = "医生评价统计")
    public Result<Map<String, Object>> doctorStats(@PathVariable Long doctorId) {
        return Result.success(evaluationService.getDoctorStats(doctorId));
    }

    @GetMapping("/dept/{deptId}/stats")
    @Operation(summary = "科室评价统计")
    public Result<Map<String, Object>> deptStats(@PathVariable Long deptId) {
        return Result.success(evaluationService.getDeptStats(deptId));
    }

    @GetMapping("/my")
    @Operation(summary = "我的评价")
    public Result<IPage<Evaluation>> myEvaluations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(evaluationService.myEvaluations(pageNum, pageSize));
    }

    @GetMapping("/check/{appointNo}")
    @Operation(summary = "检查是否可以评价")
    public Result<Boolean> canEvaluate(@PathVariable String appointNo) {
        return Result.success(evaluationService.canEvaluate(appointNo));
    }
}