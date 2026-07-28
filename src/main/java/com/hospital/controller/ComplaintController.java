package com.hospital.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hospital.common.result.Result;
import com.hospital.dto.ComplaintDTO;
import com.hospital.entity.Complaint;
import com.hospital.service.ComplaintService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/complaint")
@RequiredArgsConstructor
@Tag(name = "投诉管理", description = "医生投诉相关接口")
public class ComplaintController {

    private final ComplaintService complaintService;

    @SaIgnore  // 支持匿名投诉，不强制登录
    @PostMapping
    @Operation(summary = "提交投诉（支持匿名）")
    public Result<Void> submit(@Valid @RequestBody ComplaintDTO dto) {
        complaintService.submitComplaint(dto);
        return Result.success();
    }

    @GetMapping("/my")
    @Operation(summary = "我的投诉列表")
    public Result<IPage<Complaint>> myComplaints(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(complaintService.myComplaints(pageNum, pageSize));
    }

    @GetMapping("/{id}")
    @Operation(summary = "投诉详情")
    public Result<Complaint> detail(@PathVariable Long id) {
        return Result.success(complaintService.getComplaintDetail(id));
    }
}