package com.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.result.Result;
import com.hospital.entity.Banner;
import com.hospital.service.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "后台-轮播图管理")
@RestController
@RequestMapping("/admin/banner")
@RequiredArgsConstructor
@SaCheckRole("ADMIN") // 确保只有管理员可访问
public class AdminBannerController {

    private final BannerService bannerService;

    @Operation(summary = "分页查询轮播图列表")
    @GetMapping("/page")
    public Result<Page<Banner>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Banner> page = bannerService.page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSort));
        return Result.success(page);
    }

    @Operation(summary = "新增/更新轮播图")
    @PostMapping("/save")
    public Result<Void> save(@RequestBody Banner banner) {
        bannerService.saveOrUpdate(banner);
        return Result.success();
    }

    @Operation(summary = "删除轮播图")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bannerService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "切换显示状态")
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Banner banner = new Banner();
        banner.setId(id);
        banner.setStatus(status);
        bannerService.updateById(banner);
        return Result.success();
    }
}