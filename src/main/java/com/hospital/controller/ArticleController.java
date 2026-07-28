package com.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.result.Result;
import com.hospital.entity.Article;
import com.hospital.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Tag(name = "资讯管理")
@RestController
@RequestMapping("/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @Operation(summary = "文章列表")
    @GetMapping("/list")
    public Result<IPage<Article>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword
    ) {
        Page<Article> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Article::getStatus, 1) // 只查已发布的
                .eq(categoryId != null, Article::getCategoryId, categoryId)
                .like(StringUtils.hasText(keyword), Article::getTitle, keyword)
                .orderByDesc(Article::getCreateTime);

        return Result.success(articleService.page(page, wrapper));
    }

    @Operation(summary = "文章详情")
    @GetMapping("/{id}")
    public Result<Article> detail(@PathVariable Long id) {
        articleService.addViewCount(id); // 增加浏览量
        return Result.success(articleService.getById(id));
    }


    @SaCheckRole("ADMIN")
    @Operation(summary = "管理员-文章分页查询")
    @GetMapping("/admin/page")
    public Result<IPage<Article>> adminPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status
    ) {
        Page<Article> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(categoryId != null, Article::getCategoryId, categoryId)
                .eq(status != null, Article::getStatus, status)
                .like(StringUtils.hasText(keyword), Article::getTitle, keyword)
                .orderByDesc(Article::getCreateTime);

        return Result.success(articleService.page(page, wrapper));
    }

    @SaCheckRole("ADMIN")
    @Operation(summary = "发布/编辑文章")
    @PostMapping("/admin/save")
    public Result<Void> save(@RequestBody Article article) {
        articleService.saveOrUpdate(article);
        return Result.success();
    }

    @SaCheckRole("ADMIN")
    @Operation(summary = "删除文章")
    @DeleteMapping("/admin/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        // 使用实体类中定义的 @TableLogic 进行逻辑删除
        articleService.removeById(id);
        return Result.success();
    }

    @SaCheckRole("ADMIN")
    @Operation(summary = "切换文章发布状态")
    @PutMapping("/admin/status/{id}")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Article article = new Article();
        article.setId(id);
        article.setStatus(status);
        articleService.updateById(article);
        return Result.success();
    }
}