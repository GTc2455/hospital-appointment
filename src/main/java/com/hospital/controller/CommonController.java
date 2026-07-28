package com.hospital.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hospital.common.result.Result;
import com.hospital.dto.SearchResultVO;
import com.hospital.entity.Banner;
import com.hospital.service.BannerService;
import com.hospital.service.FileService;
import com.hospital.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "运营配置")
@RestController
@RequestMapping("/common")
@RequiredArgsConstructor
public class CommonController {


    private final BannerService bannerService;

    private final FileService fileService;

    private final SearchService searchService;

    @Operation(summary = "获取首页轮播图")
    @GetMapping("/banners")
    public Result<List<Banner>> banners() {
        List<Banner> list = bannerService.list(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1) // 只查显示的
                .orderByAsc(Banner::getSort) // 按排序号
                .orderByDesc(Banner::getCreateTime));
        return Result.success(list);
    }

    // ✅ 新增：通用上传接口
    @Operation(summary = "上传图片/图标")
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        String url = fileService.upload(file);
        return Result.success(url); // 直接返回图片 URL
    }

    // ✅ 新增：聚合搜索接口
    @Operation(summary = "全局聚合搜索")
    @GetMapping("/search")
    public Result<SearchResultVO> search(@RequestParam String keyword) {
        return Result.success(searchService.search(keyword));
    }
}