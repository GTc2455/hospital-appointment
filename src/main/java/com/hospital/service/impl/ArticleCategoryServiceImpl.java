package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.ArticleCategory;
import com.hospital.mapper.ArticleCategoryMapper;
import com.hospital.service.ArticleCategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ArticleCategoryServiceImpl extends ServiceImpl<ArticleCategoryMapper, ArticleCategory> implements ArticleCategoryService {

    @Override
    public List<ArticleCategory> listActiveCategories() {
        return this.list(new LambdaQueryWrapper<ArticleCategory>()
                .eq(ArticleCategory::getStatus, 1) // 假设 1 为启用
                .orderByAsc(ArticleCategory::getSort));
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        ArticleCategory category = new ArticleCategory();
        category.setId(id);
        category.setStatus(status);
        this.updateById(category);
    }

    @Override
    @Transactional
    public void batchUpdateSort(Map<Long, Integer> sortMap) {
        List<ArticleCategory> categories = new ArrayList<>();
        sortMap.forEach((id, sort) -> {
            ArticleCategory c = new ArticleCategory();
            c.setId(id);
            c.setSort(sort);
            categories.add(c);
        });
        this.updateBatchById(categories);
    }
}