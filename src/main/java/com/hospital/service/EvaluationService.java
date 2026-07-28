package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.dto.EvaluationDTO;
import com.hospital.entity.Evaluation;

import java.util.Map;

public interface EvaluationService extends IService<Evaluation> {

    /**
     * 提交评价
     */
    void submitEvaluation(EvaluationDTO dto);

    /**
     * 分页查询评价
     */
    IPage<Evaluation> pageEvaluation(Integer pageNum, Integer pageSize, Long doctorId, Long deptId);

    /**
     * 查询医生评价统计
     */
    Map<String, Object> getDoctorStats(Long doctorId);

    /**
     * 查询科室评价统计
     */
    Map<String, Object> getDeptStats(Long deptId);

    /**
     * 回复评价
     */
    void replyEvaluation(Long id, String reply);

    /**
     * 我的评价列表
     */
    IPage<Evaluation> myEvaluations(Integer pageNum, Integer pageSize);

    /**
     * 检查是否可以评价
     */
    boolean canEvaluate(String appointNo);
}