package com.hospital.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;

import com.hospital.common.result.Result;
import com.hospital.dto.FeedbackQueryDTO;
import com.hospital.dto.FeedbackSubmitDTO;
import com.hospital.dto.FeedbackVO;
import com.hospital.enums.FeedbackTypeEnum;
import com.hospital.service.FeedbackService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "用户反馈", description = "用户反馈相关接口")
@RestController
@RequestMapping("/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @Operation(summary = "提交反馈")
    @PostMapping("/submit")
    public Result<Long> submit(@RequestBody @Validated FeedbackSubmitDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        Long id = feedbackService.submit(dto, userId);
        return Result.success(id, "反馈提交成功，感谢您的宝贵意见！");
    }

    @Operation(summary = "我的反馈列表")
    @GetMapping("/my-list")
    public Result<IPage<FeedbackVO>> myList(FeedbackQueryDTO query) {
        Long userId = StpUtil.getLoginIdAsLong();
        if (userId == null) {
            return Result.error("请先登录");
        }
        IPage<FeedbackVO> page = feedbackService.myFeedbackList(query, userId);
        return Result.success(page);
    }

    @Operation(summary = "反馈详情")
    @GetMapping("/detail/{id}")
    public Result<FeedbackVO> detail(@PathVariable Long id) {
        FeedbackVO vo = feedbackService.detail(id);
        return Result.success(vo);
    }

    @Operation(summary = "统计我的反馈")
    @GetMapping("/my-stats")
    public Result<Map<String, Long>> myStats() {
        Long userId = StpUtil.getLoginIdAsLong();
        Map<String, Long> stats = feedbackService.countStats(userId);
        return Result.success(stats);
    }

    @Operation(summary = "删除我的反馈")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        if (userId == null) {
            return Result.error("请先登录");
        }
        feedbackService.deleteByUser(id, userId);
        return Result.success("删除成功");
    }

    @Operation(summary = "获取反馈类型列表")
    @GetMapping("/types")
    public Result<List<Map<String, String>>> getTypes() {
        List<Map<String, String>> types = Arrays.stream(FeedbackTypeEnum.values())
                .map(e -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("value", e.name());
                    map.put("label", e.getDesc());
                    return map;
                })
                .collect(Collectors.toList());
        return Result.success(types);
    }
}