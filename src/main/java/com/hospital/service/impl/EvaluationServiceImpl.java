package com.hospital.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.exception.BusinessException;
import com.hospital.dto.EvaluationDTO;
import com.hospital.entity.Appointment;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.entity.Evaluation;
import com.hospital.mapper.EvaluationMapper;
import com.hospital.service.AppointmentService;
import com.hospital.service.DepartmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EvaluationServiceImpl extends ServiceImpl<EvaluationMapper, Evaluation>
        implements EvaluationService {

    private final AppointmentService appointmentService;

    private final DoctorService doctorService; // 注入医生服务
    private final DepartmentService departmentService; // 注入科室服务

    @Override
    @Transactional
    public void submitEvaluation(EvaluationDTO dto) {
        Long patientId = StpUtil.getLoginIdAsLong();

        // 查询预约记录
        Appointment appointment = appointmentService.getOne(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getAppointNo, dto.getAppointNo()));

        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }

        // 检查预约状态（必须是已就诊）
        if (appointment.getStatus() != 1) {
            throw new BusinessException("只能对已就诊的预约进行评价");
        }

        // 检查是否已评价
        long count = this.count(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getAppointNo, dto.getAppointNo()));
        if (count > 0) {
            throw new BusinessException("该预约已评价，不能重复评价");
        }

        // 创建评价
        Evaluation evaluation = new Evaluation();
        evaluation.setAppointNo(dto.getAppointNo());
        evaluation.setPatientId(patientId);
        evaluation.setDoctorId(appointment.getDoctorId());
        evaluation.setDeptId(appointment.getDeptId());
        evaluation.setScore(dto.getScore());
        evaluation.setContent(dto.getContent());
        evaluation.setIsAnonymous(dto.getIsAnonymous() != null ? dto.getIsAnonymous() : 0);
        evaluation.setStatus(1);
        evaluation.setCreateTime(LocalDateTime.now());

        this.save(evaluation);
    }

    @Override
    public IPage<Evaluation> pageEvaluation(Integer pageNum, Integer pageSize, Long doctorId, Long deptId) {
        Page<Evaluation> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectEvaluationPage(page, doctorId, deptId);
    }

    @Override
    public Map<String, Object> getDoctorStats(Long doctorId) {
        Map<String, Object> stats = baseMapper.selectDoctorEvaluationStats(doctorId);
        if (stats == null) {
            stats = new HashMap<>();
            stats.put("total_count", 0);
            stats.put("avg_score", 0.0);
        }
        return stats;
    }

    @Override
    public Map<String, Object> getDeptStats(Long deptId) {
        Map<String, Object> stats = baseMapper.selectDeptEvaluationStats(deptId);
        if (stats == null) {
            stats = new HashMap<>();
            stats.put("total_count", 0);
            stats.put("avg_score", 0.0);
        }
        return stats;
    }

    @Override
    public void replyEvaluation(Long id, String reply) {
        Evaluation evaluation = this.getById(id);
        if (evaluation == null) {
            throw new BusinessException("评价不存在");
        }

        evaluation.setReply(reply);
        evaluation.setReplyTime(LocalDateTime.now());
        this.updateById(evaluation);
    }

//    @Override
//    public IPage<Evaluation> myEvaluations(Integer pageNum, Integer pageSize) {
//        Long patientId = StpUtil.getLoginIdAsLong();
//        Page<Evaluation> page = new Page<>(pageNum, pageSize);
//
//        return this.page(page, new LambdaQueryWrapper<Evaluation>()
//                .eq(Evaluation::getPatientId, patientId)
//                .orderByDesc(Evaluation::getCreateTime));
//    }

    @Override
    public IPage<Evaluation> myEvaluations(Integer pageNum, Integer pageSize) {
        Long patientId = StpUtil.getLoginIdAsLong();

        // 1. 先查原始评价数据
        Page<Evaluation> page = new Page<>(pageNum, pageSize);
        this.page(page, new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getPatientId, patientId)
                .orderByDesc(Evaluation::getCreateTime));

        List<Evaluation> records = page.getRecords();
        if (records.isEmpty()) {
            return page; // 没数据直接返回
        }

        // 2. 收集所有的 doctorId 和 deptId (避免循环查库)
        Set<Long> doctorIds = records.stream()
                .map(Evaluation::getDoctorId)
                .collect(Collectors.toSet());

        Set<Long> deptIds = records.stream()
                .map(Evaluation::getDeptId)
                .collect(Collectors.toSet());

        // 3. 批量查询医生信息
        Map<Long, Doctor> doctorMap = new HashMap<>();
        if (!doctorIds.isEmpty()) {
            List<Doctor> doctors = doctorService.listByIds(doctorIds);
            // 转成 Map<ID, Doctor> 方便取用
            doctorMap = doctors.stream().collect(Collectors.toMap(Doctor::getId, Function.identity()));
        }

        // 4. 批量查询科室信息
        Map<Long, Department> deptMap = new HashMap<>();
        if (!deptIds.isEmpty()) {
            List<Department> depts = departmentService.listByIds(deptIds);
            deptMap = depts.stream().collect(Collectors.toMap(Department::getId, Function.identity()));
        }

        // 5. 遍历列表，手动填充“非数据库字段”
        for (Evaluation item : records) {
            // 填充医生信息
            Doctor doctor = doctorMap.get(item.getDoctorId());
            if (doctor != null) {
                item.setDoctorName(doctor.getName());
                item.setDoctorPhoto(doctor.getPhoto()); // 假设医生实体里字段叫 photo
            }

            // 填充科室信息
            Department dept = deptMap.get(item.getDeptId());
            if (dept != null) {
                item.setDeptName(dept.getName());
            }
        }

        return page;
    }

    @Override
    public boolean canEvaluate(String appointNo) {
        Long patientId = StpUtil.getLoginIdAsLong();

        // 查询预约
        Appointment appointment = appointmentService.getOne(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getAppointNo, appointNo)
                .eq(Appointment::getPatientId, patientId));

        if (appointment == null || appointment.getStatus() != 1) {
            return false;
        }

        // 检查是否已评价
        long count = this.count(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getAppointNo, appointNo));

        return count == 0;
    }
}