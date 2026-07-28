package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.exception.BusinessException;
import com.hospital.common.result.ResultCode;
import com.hospital.dto.DoctorProfileDTO;
import com.hospital.entity.*;
import com.hospital.mapper.*;
import com.hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl extends ServiceImpl<DoctorMapper, Doctor> implements DoctorService {

    private final ScheduleMapper scheduleMapper;
    private final AppointmentMapper appointmentMapper;
    private final EvaluationMapper evaluationMapper;
    private final DepartmentMapper departmentMapper;
    private final UserMapper userMapper;

    @Override
    public IPage<Doctor> pageDoctor(Integer pageNum, Integer pageSize, Long deptId, String name) {
        Page<Doctor> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectDoctorPage(page, deptId, name);
    }

    @Override
    public Doctor getDoctorDetail(Long id) {
        Doctor doctor = baseMapper.selectDoctorById(id);
        if (doctor == null) {
            throw new BusinessException(ResultCode.DOCTOR_NOT_FOUND);
        }
        return doctor;
    }

    // ==================== 医生端接口实现 ====================

    @Override
    public Doctor getByUserId(Long userId) {

        Doctor doctor = this.getOne(new LambdaQueryWrapper<Doctor>()
                .eq(Doctor::getUserId, userId));

        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }
        doctor.setDepartmentName(departmentMapper.selectById(doctor.getDeptId()).getName());



        return doctor;
    }

    @Override
    @Transactional
    public void updateProfile(Long userId, DoctorProfileDTO dto) {
        Doctor doctor = getByUserId(userId);
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }

        // 只更新允许修改的字段
        if (dto.getSpecialty() != null) {
            doctor.setSpecialty(dto.getSpecialty());
        }
        if (dto.getIntroduction() != null) {
            doctor.setIntroduction(dto.getIntroduction());
        }
        if (dto.getAvatar() != null) {
            doctor.setPhoto(dto.getAvatar());
        }
        if (dto.getConsultationFee() != null) {
            doctor.setRegFee(dto.getConsultationFee());
        }

        this.updateById(doctor);
    }

    @Override
    public List<Schedule> getMySchedules(Long userId, LocalDate startDate, LocalDate endDate) {
        Doctor doctor = getByUserId(userId);
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }

        if (startDate == null) {
            startDate = LocalDate.now();
        }
        if (endDate == null) {
            endDate = startDate.plusDays(14);
        }

        return scheduleMapper.selectList(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getDoctorId, doctor.getId())
                .ge(Schedule::getScheduleDate, startDate)
                .le(Schedule::getScheduleDate, endDate)
                .eq(Schedule::getDeleted, 0)
                .orderByAsc(Schedule::getScheduleDate)
                .orderByAsc(Schedule::getTimePeriod));
    }

    @Override
    public IPage<Appointment> getMyAppointments(Long userId, Integer pageNum, Integer pageSize,
                                                LocalDate date, Integer status, String patientName) { // ✅ 参数增加 patientName
        Doctor doctor = getByUserId(userId);
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }

        Page<Appointment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getDoctorId, doctor.getId())
                .eq(Appointment::getDeleted, 0);

        // ✅ 新增：如果有 patientName，则进行模糊查询
        if (patientName != null && !patientName.isEmpty()) {
            wrapper.like(Appointment::getPatientName, patientName);
        }

        if (date != null) {
            wrapper.eq(Appointment::getAppointDate, date);
        }
        if (status != null) {
            wrapper.eq(Appointment::getStatus, status);
        }

        wrapper.orderByDesc(Appointment::getAppointDate)
                .orderByAsc(Appointment::getSequenceNo);

        return appointmentMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional
    public void completeAppointment(Long userId, Long appointmentId) {
        Doctor doctor = getByUserId(userId);
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }

        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }

        // 验证是否是自己的预约
        if (!appointment.getDoctorId().equals(doctor.getId())) {
            throw new BusinessException("无权操作此预约");
        }

        if (appointment.getStatus() != 1) {
            throw new BusinessException("该预约状态无法完成就诊");
        }

        // 更新状态为已就诊
        appointment.setStatus(2);
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentMapper.updateById(appointment);
    }

    @Override
    public IPage<Evaluation> getMyEvaluations(Long userId, Integer pageNum, Integer pageSize) {
        Doctor doctor = getByUserId(userId);
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }

        Page<Evaluation> page = new Page<>(pageNum, pageSize);
        Page<Evaluation> result = evaluationMapper.selectPage(page, new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getDoctorId, doctor.getId())
                .eq(Evaluation::getStatus, 1)
                .orderByDesc(Evaluation::getCreateTime));
        // 补充患者姓名
        for (Evaluation evaluation : result.getRecords()) {
            User patient = userMapper.selectById(evaluation.getPatientId());
            if (patient != null) {
                evaluation.setPatientName(patient.getUsername()); // 假设 Evaluation 实体有 setPatientName 方法
            }
        }
        return result;
    }

    @Override
    @Transactional
    public void replyEvaluation(Long userId, Long evaluationId, String reply) {
        Doctor doctor = getByUserId(userId);
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }

        Evaluation evaluation = evaluationMapper.selectById(evaluationId);
        if (evaluation == null) {
            throw new BusinessException("评价不存在");
        }

        // 验证是否是对自己的评价
        if (!evaluation.getDoctorId().equals(doctor.getId())) {
            throw new BusinessException("无权回复此评价");
        }

        evaluation.setReply(reply);
        evaluation.setReplyTime(LocalDateTime.now());
        evaluationMapper.updateById(evaluation);
    }

    @Override
    public Map<String, Object> getMyStatistics(Long userId) {
        Doctor doctor = getByUserId(userId);
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }

        Map<String, Object> stats = new HashMap<>();

        // 今日预约数
        long todayCount = appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getDoctorId, doctor.getId())
                .eq(Appointment::getAppointDate, LocalDate.now())
                .eq(Appointment::getDeleted, 0));
        stats.put("todayAppointments", todayCount);

        // 今日待就诊
        long todayPending = appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getDoctorId, doctor.getId())
                .eq(Appointment::getAppointDate, LocalDate.now())
                .eq(Appointment::getStatus, 1)
                .eq(Appointment::getDeleted, 0));
        stats.put("todayPending", todayPending);

        // 总预约数
        long totalAppointments = appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getDoctorId, doctor.getId())
                .eq(Appointment::getDeleted, 0));
        stats.put("totalAppointments", totalAppointments);

        // 已完成就诊
        long completedCount = appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getDoctorId, doctor.getId())
                .eq(Appointment::getStatus, 2)
                .eq(Appointment::getDeleted, 0));
        stats.put("completedAppointments", completedCount);

        // 评价数
        long evaluationCount = evaluationMapper.selectCount(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getDoctorId, doctor.getId())
                .eq(Evaluation::getStatus, 1));
        stats.put("evaluationCount", evaluationCount);

        // 平均评分
        Map<String, Object> scoreStats = evaluationMapper.selectDoctorEvaluationStats(doctor.getId());
        stats.put("avgScore", scoreStats != null ? scoreStats.get("avg_score") : 0);

        return stats;
    }
}