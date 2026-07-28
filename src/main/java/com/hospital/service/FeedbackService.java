package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.dto.FeedbackQueryDTO;
import com.hospital.dto.FeedbackReplyDTO;
import com.hospital.dto.FeedbackSubmitDTO;
import com.hospital.entity.Feedback;
import com.hospital.dto.FeedbackVO;

import java.util.Map;

public interface FeedbackService extends IService<Feedback> {

    /**
     * 用户提交反馈
     */
    Long submit(FeedbackSubmitDTO dto, Long userId);

    /**
     * 分页查询反馈列表
     */
    IPage<FeedbackVO> pageList(FeedbackQueryDTO query);

    /**
     * 查询我的反馈列表
     */
    IPage<FeedbackVO> myFeedbackList(FeedbackQueryDTO query, Long userId);

    /**
     * 查询反馈详情
     */
    FeedbackVO detail(Long id);

    /**
     * 管理员回复反馈
     */
    void reply(FeedbackReplyDTO dto, Long adminUserId);

    /**
     * 更新状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 统计各状态数量
     */
    Map<String, Long> countStats(Long userId);

    /**
     * 用户删除反馈
     */
    void deleteByUser(Long id, Long userId);
}