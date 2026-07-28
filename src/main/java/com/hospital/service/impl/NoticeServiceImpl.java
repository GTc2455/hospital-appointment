package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.Notice;
import com.hospital.mapper.NoticeMapper;
import com.hospital.service.NoticeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 公告 Service 实现类
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        Notice notice = new Notice();
        notice.setId(id);
        notice.setStatus(status);

        // 如果是变更为发布状态，同步更新发布时间
        if (status == 1) {
            notice.setPublishTime(LocalDateTime.now());
        }

        this.updateById(notice);
    }

    @Override
    public IPage<Notice> getPublishedPage(Integer pageNum, Integer pageSize, Integer type) {
        Page<Notice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();

        // 过滤条件：已发布 (status=1)、未删除 (deleted=0)
        wrapper.eq(Notice::getStatus, 1)
                .eq(type != null, Notice::getType, type)
                .orderByDesc(Notice::getPublishTime); // 按发布时间倒序排

        return this.page(page, wrapper);
    }
}