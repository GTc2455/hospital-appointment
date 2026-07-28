package com.hospital.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;

import com.hospital.common.result.Result;
import com.hospital.dto.FeedbackQueryDTO;
import com.hospital.dto.FeedbackReplyDTO;
import com.hospital.dto.FeedbackVO;
import com.hospital.service.FeedbackService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "反馈管理", description = "反馈相关接口")
@RestController
@RequestMapping("/admin/feedback")
@RequiredArgsConstructor
public class AdminFeedbackController {

    private final FeedbackService feedbackService;

    @Operation(summary = "反馈列表")
    @GetMapping("/list")
    public Result<IPage<FeedbackVO>> list(FeedbackQueryDTO query) {
        IPage<FeedbackVO> page = feedbackService.pageList(query);
        return Result.success(page);
    }

    @Operation(summary = "反馈详情")
    @GetMapping("/detail/{id}")
    public Result<FeedbackVO> detail(@PathVariable Long id) {
        FeedbackVO vo = feedbackService.detail(id);
        return Result.success(vo);
    }

    @Operation(summary = "回复反馈")
    @PostMapping("/reply")
    public Result<Void> reply(@RequestBody @Validated FeedbackReplyDTO dto) {
        Long adminUserId = StpUtil.getLoginIdAsLong();
        feedbackService.reply(dto, adminUserId);
        return Result.success("回复成功");
    }

    @Operation(summary = "更新状态")
    @PutMapping("/status")
    public Result<Void> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        feedbackService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }

    @Operation(summary = "统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Long>> stats() {
        Map<String, Long> stats = feedbackService.countStats(null);
        return Result.success(stats);
    }

    @Operation(summary = "删除反馈")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        feedbackService.removeById(id);
        return Result.success("删除成功");
    }

    @Operation(summary = "批量删除")
    @DeleteMapping("/batch-delete")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        feedbackService.removeByIds(ids);
        return Result.success("删除成功");
    }
}