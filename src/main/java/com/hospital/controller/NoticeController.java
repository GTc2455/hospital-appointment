package com.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaIgnore;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.result.Result;
import com.hospital.entity.Notice;
import com.hospital.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Tag(name = "公告管理")
@RestController
@RequestMapping("/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    // --- 用户端接口 ---

    @SaIgnore
    @Operation(summary = "获取公告列表（已发布）")
    @GetMapping("/list")
    public Result<IPage<Notice>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer type) {

        Page<Notice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();

        // 仅查询状态为“发布”且未删除的公告
        wrapper.eq(Notice::getStatus, 1)
                .eq(type != null, Notice::getType, type)
                .orderByDesc(Notice::getPublishTime);

        return Result.success(noticeService.page(page, wrapper));
    }

    @SaIgnore
    @Operation(summary = "查看公告详情")
    @GetMapping("/{id}")
    public Result<Notice> detail(@PathVariable Long id) {
        return Result.success(noticeService.getById(id));
    }

    // --- 管理端接口 ---

    @SaCheckRole("ADMIN")
    @Operation(summary = "管理端-分页查询")
    @GetMapping("/admin/page")
    public Result<IPage<Notice>> adminPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        Page<Notice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();

        wrapper.like(StringUtils.hasText(keyword), Notice::getTitle, keyword)
                .eq(status != null, Notice::getStatus, status)
                .orderByDesc(Notice::getCreateTime);

        return Result.success(noticeService.page(page, wrapper));
    }

    @SaCheckRole("ADMIN")
    @Operation(summary = "新增或更新公告")
    @PostMapping("/save")
    public Result<Void> save(@RequestBody Notice notice) {
        if (notice.getId() == null && notice.getStatus() == 1) {
            notice.setPublishTime(LocalDateTime.now());
        }
        noticeService.saveOrUpdate(notice);
        return Result.success();
    }

    @SaCheckRole("ADMIN")
    @Operation(summary = "删除公告（逻辑删除）")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.removeById(id);
        return Result.success();
    }

    @SaCheckRole("ADMIN")
    @Operation(summary = "切换公告状态（发布/下架）")
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Notice notice = new Notice();
        notice.setId(id);
        notice.setStatus(status);
        if (status == 1) {
            notice.setPublishTime(LocalDateTime.now());
        }
        noticeService.updateById(notice);
        return Result.success();
    }
}