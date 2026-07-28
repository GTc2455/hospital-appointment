package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.Notice;

/**
 * 公告 Service 接口
 */
public interface NoticeService extends IService<Notice> {

    /**
     * 切换公告发布状态
     * @param id 公告ID
     * @param status 目标状态 (0-下架, 1-发布)
     */
    void updateStatus(Long id, Integer status);

    /**
     * 分页查询已发布的公告（用户端）
     */
    IPage<Notice> getPublishedPage(Integer pageNum, Integer pageSize, Integer type);
}