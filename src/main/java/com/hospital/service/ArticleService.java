package com.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.Article;

public interface ArticleService extends IService<Article> {
    void addViewCount(Long id);
}