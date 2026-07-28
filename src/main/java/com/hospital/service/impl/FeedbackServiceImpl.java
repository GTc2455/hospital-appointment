package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.dto.FeedbackQueryDTO;
import com.hospital.dto.FeedbackReplyDTO;
import com.hospital.dto.FeedbackSubmitDTO;
import com.hospital.entity.Feedback;
import com.hospital.enums.FeedbackStatusEnum;
import com.hospital.common.exception.BusinessException;
import com.hospital.mapper.FeedbackMapper;
import com.hospital.service.FeedbackService;
import com.hospital.dto.FeedbackVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl extends ServiceImpl<FeedbackMapper, Feedback> implements FeedbackService {

    private final FeedbackMapper feedbackMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submit(FeedbackSubmitDTO dto, Long userId) {
        Feedback feedback = new Feedback();
        BeanUtils.copyProperties(dto, feedback);
        feedback.setUserId(userId);
        feedback.setStatus(FeedbackStatusEnum.PENDING.getCode());
        feedback.setPriority(0);
        this.save(feedback);
        return feedback.getId();
    }

    @Override
    public IPage<FeedbackVO> pageList(FeedbackQueryDTO query) {
        Page<FeedbackVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<FeedbackVO> result = feedbackMapper.selectFeedbackPage(page, query);
        // 处理图片列表
        result.getRecords().forEach(this::processVO);
        return result;
    }

    @Override
    public IPage<FeedbackVO> myFeedbackList(FeedbackQueryDTO query, Long userId) {
        query.setUserId(userId);
        return pageList(query);
    }

    @Override
    public FeedbackVO detail(Long id) {
        FeedbackVO vo = feedbackMapper.selectFeedbackDetail(id);
        if (vo == null) {
            throw new BusinessException("反馈不存在");
        }
        processVO(vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reply(FeedbackReplyDTO dto, Long adminUserId) {
        Feedback feedback = this.getById(dto.getId());
        if (feedback == null) {
            throw new BusinessException("反馈不存在");
        }

        feedback.setReply(dto.getReply());
        feedback.setReplyUserId(adminUserId);
        feedback.setReplyTime(LocalDateTime.now());
        feedback.setStatus(dto.getStatus() != null ? dto.getStatus() : FeedbackStatusEnum.REPLIED.getCode());
        this.updateById(feedback);

        // TODO: 可以发送通知给用户（短信/推送/站内信）
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Feedback feedback = new Feedback();
        feedback.setId(id);
        feedback.setStatus(status);
        this.updateById(feedback);
    }

    @Override
    public Map<String, Long> countStats(Long userId) {
        List<Map<String, Object>> list = feedbackMapper.countByStatus(userId);

        Map<String, Long> stats = new HashMap<>();
        stats.put("total", 0L);
        stats.put("pending", 0L);
        stats.put("processing", 0L);
        stats.put("replied", 0L);
        stats.put("closed", 0L);

        long total = 0;
        for (Map<String, Object> item : list) {
            Integer status = (Integer) item.get("status");
            Long count = ((Number) item.get("count")).longValue();
            total += count;

            switch (status) {
                case 0: stats.put("pending", count); break;
                case 1: stats.put("processing", count); break;
                case 2: stats.put("replied", count); break;
                case 3: stats.put("closed", count); break;
            }
        }
        stats.put("total", total);
        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByUser(Long id, Long userId) {
        Feedback feedback = this.getById(id);
        if (feedback == null) {
            throw new BusinessException("反馈不存在");
        }
        if (!feedback.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此反馈");
        }
        this.removeById(id);
    }

    /**
     * 处理VO（图片字符串转列表，状态文本等）
     */
    private void processVO(FeedbackVO vo) {
        // 图片字符串转列表
        if (vo.getImages() != null && !vo.getImages().isEmpty()) {
            vo.setImageList(Arrays.asList(vo.getImages().split(",")));
        }
        // 状态文本
        vo.setStatusText(getStatusText(vo.getStatus()));
    }

    private String getStatusText(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "待处理";
            case 1: return "处理中";
            case 2: return "已回复";
            case 3: return "已关闭";
            default: return "";
        }
    }
}