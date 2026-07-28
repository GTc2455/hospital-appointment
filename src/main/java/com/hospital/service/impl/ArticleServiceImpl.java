package com.hospital.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.Article;
import com.hospital.mapper.ArticleMapper;
import com.hospital.service.ArticleService;
import org.springframework.stereotype.Service;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {
    @Override
    public void addViewCount(Long id) {
        // 简单实现：先查后更，高并发下需优化为 update article set view_count = view_count + 1
        // 简单的 SQL 原子自增，防止并发问题
        this.baseMapper.updateViewCount(id);
    }
}