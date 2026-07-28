package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.entity.Evaluation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

@Mapper
public interface EvaluationMapper extends BaseMapper<Evaluation> {

    /**
     * 分页查询评价（包含关联信息）
     */
    IPage<Evaluation> selectEvaluationPage(Page<Evaluation> page,
                                           @Param("doctorId") Long doctorId,
                                           @Param("deptId") Long deptId);

    /**
     * 查询医生评价统计
     */
    Map<String, Object> selectDoctorEvaluationStats(@Param("doctorId") Long doctorId);

    /**
     * 查询科室评价统计
     */
    Map<String, Object> selectDeptEvaluationStats(@Param("deptId") Long deptId);
}