package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.dto.DoctorProfileDTO;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Evaluation;
import com.hospital.entity.Schedule;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface DoctorService extends IService<Doctor> {

    /**
     * 分页查询医生
     */
    IPage<Doctor> pageDoctor(Integer pageNum, Integer pageSize, Long deptId, String name);

    /**
     * 获取医生详情
     */
    Doctor getDoctorDetail(Long id);

    // ==================== 医生端接口 ====================

    /**
     * 根据用户ID获取医生信息
     */
    Doctor getByUserId(Long userId);

    /**
     * 更新医生个人信息
     */
    void updateProfile(Long userId, DoctorProfileDTO dto);

    /**
     * 获取医生排班
     */
    List<Schedule> getMySchedules(Long userId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取医生预约列表
     */
    IPage<Appointment> getMyAppointments(Long userId, Integer pageNum, Integer pageSize,
                                         LocalDate date, Integer status, String patientName);

    /**
     * 完成就诊
     */
    void completeAppointment(Long userId, Long appointmentId);

    /**
     * 获取医生评价列表
     */
    IPage<Evaluation> getMyEvaluations(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 回复评价
     */
    void replyEvaluation(Long userId, Long evaluationId, String reply);

    /**
     * 获取医生统计数据
     */
    Map<String, Object> getMyStatistics(Long userId);
}