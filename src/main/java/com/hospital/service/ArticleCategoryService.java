package com.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.ArticleCategory;
import java.util.List;
import java.util.Map;

public interface ArticleCategoryService extends IService<ArticleCategory> {
    // 获取状态为 1 (可用) 的分类，并按 sort 排序
    List<ArticleCategory> listActiveCategories();

    // 更新指定 ID 的状态
    void updateStatus(Long id, Integer status);

    // 批量更新排序：Map<ID, 排序值>
    void batchUpdateSort(Map<Long, Integer> sortMap);
}