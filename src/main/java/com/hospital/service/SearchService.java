package com.hospital.service;

import com.hospital.dto.SearchResultVO;

public interface SearchService {
    /**
     * 全局聚合搜索
     * @param keyword 搜索关键词
     * @return 聚合结果
     */
    SearchResultVO search(String keyword);
}