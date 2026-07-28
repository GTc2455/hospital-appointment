package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.FeedbackQueryDTO;
import com.hospital.entity.Feedback;
import com.hospital.dto.FeedbackVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface FeedbackMapper extends BaseMapper<Feedback> {

    /**
     * 分页查询反馈列表（含用户信息）
     */
    IPage<FeedbackVO> selectFeedbackPage(Page<FeedbackVO> page, @Param("query") FeedbackQueryDTO query);

    /**
     * 查询反馈详情
     */
    FeedbackVO selectFeedbackDetail(@Param("id") Long id);

    /**
     * 统计各状态数量
     */
    List<Map<String, Object>> countByStatus(@Param("userId") Long userId);
}