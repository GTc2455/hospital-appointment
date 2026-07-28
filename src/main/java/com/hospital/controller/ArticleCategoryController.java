package com.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaIgnore;
import com.hospital.common.result.Result;
import com.hospital.entity.ArticleCategory;
import com.hospital.service.ArticleCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/article/category")
@RequiredArgsConstructor
@Tag(name = "文章分类管理")
public class ArticleCategoryController {

    private final ArticleCategoryService categoryService;

    @SaIgnore
    @GetMapping("/list")
    @Operation(summary = "获取可用分类列表（公开）")
    public Result<List<ArticleCategory>> listActive() {
        return Result.success(categoryService.listActiveCategories());
    }

    @SaCheckRole("admin")
    @GetMapping("/all")
    @Operation(summary = "获取全部分类（管理员）")
    public Result<List<ArticleCategory>> listAll() {
        return Result.success(categoryService.list());
    }

    @SaIgnore
    @GetMapping("/{id}")
    @Operation(summary = "获取分类详情（公开）")
    public Result<ArticleCategory> detail(@PathVariable Long id) {
        return Result.success(categoryService.getById(id));
    }

    @SaCheckRole("admin")
    @PostMapping
    @Operation(summary = "新增分类（管理员）")
    public Result<Void> add(@RequestBody ArticleCategory category) {
        categoryService.save(category);
        return Result.success();
    }

    @SaCheckRole("admin")
    @PutMapping("/{id}")
    @Operation(summary = "更新分类（管理员）")
    public Result<Void> update(@PathVariable Long id, @RequestBody ArticleCategory category) {
        category.setId(id);
        categoryService.updateById(category);
        return Result.success();
    }

    @SaCheckRole("admin")
    @DeleteMapping("/{id}")
    @Operation(summary = "删除分类（管理员）")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.success();
    }

    @SaCheckRole("admin")
    @PutMapping("/status/{id}")
    @Operation(summary = "更新状态（管理员）")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        categoryService.updateStatus(id, status);
        return Result.success();
    }

    @SaCheckRole("admin")
    @PutMapping("/sort/batch")
    @Operation(summary = "批量更新排序（管理员）")
    public Result<Void> batchUpdateSort(@RequestBody Map<Long, Integer> sortMap) {
        categoryService.batchUpdateSort(sortMap);
        return Result.success();
    }
}