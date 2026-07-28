package com.hospital.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.exception.BusinessException;
import com.hospital.dto.MedicalRecordDTO;
import com.hospital.dto.MedicalRecordUpdateDTO;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.MedicalRecord;
import com.hospital.entity.PatientMember;
import com.hospital.mapper.MedicalRecordMapper;
import com.hospital.mapper.PatientMemberMapper;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.MedicalRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class MedicalRecordServiceImpl extends ServiceImpl<MedicalRecordMapper, MedicalRecord>
        implements MedicalRecordService {

    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final PatientMemberMapper patientMemberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MedicalRecord createRecord(Long doctorUserId, MedicalRecordDTO dto) {
        // 1. 验证医生身份
        Doctor doctor = doctorService.getByUserId(doctorUserId);
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }

        // 2. 验证预约信息
        Appointment appointment = appointmentService.getById(dto.getAppointmentId());
        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }

        // 验证是否是该医生的预约
        if (!appointment.getDoctorId().equals(doctor.getId())) {
            throw new BusinessException("无权为此预约创建病历");
        }

        // 验证预约状态（必须是待就诊或已就诊）
        if (appointment.getStatus() != 0 && appointment.getStatus() != 1) {
            throw new BusinessException("该预约状态无法创建病历");
        }

        // 3. 检查是否已存在病历
        MedicalRecord existRecord = this.getOne(new LambdaQueryWrapper<MedicalRecord>()
                .eq(MedicalRecord::getAppointmentId, dto.getAppointmentId()));
        if (existRecord != null) {
            throw new BusinessException("该预约已存在病历记录");
        }

        // ✅ 4. 查询就诊人详细信息 (为了获取性别、年龄)
        PatientMember patient = patientMemberMapper.selectById(appointment.getPatientId());
        if (patient == null) {
            throw new BusinessException("就诊人档案不存在");
        }

        // 5. 创建病历
        MedicalRecord record = new MedicalRecord();
        record.setRecordNo(generateRecordNo());
        record.setAppointmentId(dto.getAppointmentId());

        // 设置 ID (这里是就诊人ID，正确)
        record.setPatientId(appointment.getPatientId());

        // 🟢【重要修改】设置快照信息
        // 姓名：优先用预约单里的快照（因为预约时的名字是当时确认过的）
        record.setPatientName(appointment.getPatientName());

        // 性别：从就诊人表获取
        record.setGender(patient.getGender());

        // 年龄：根据出生日期动态计算 (建议 MedicalRecord 表里加个 age 字段)
        if (patient.getBirthday() != null) {
            record.setAge(Period.between(patient.getBirthday(), LocalDate.now()).getYears());
        }

        record.setDoctorId(doctor.getId());
        record.setDeptId(appointment.getDeptId());
        record.setVisitDate(LocalDate.now());

        // 填充病历内容
        record.setChiefComplaint(dto.getChiefComplaint());
        record.setPresentIllness(dto.getPresentIllness());
        record.setPastHistory(dto.getPastHistory());
        record.setAllergyHistory(dto.getAllergyHistory());
        record.setPhysicalExam(dto.getPhysicalExam());
        record.setDiagnosis(dto.getDiagnosis());
        record.setTreatmentPlan(dto.getTreatmentPlan());
        record.setPrescription(dto.getPrescription());
        record.setAdvice(dto.getAdvice());
        record.setCreateTime(LocalDateTime.now());

        this.save(record);

        // 6. 更新预约状态为已就诊
        // 如果当前是待就诊(0)，改为已就诊(1)
        // 注意：如果你系统的流程是写完病历就算“完成”，也可以直接改为已完成(2)，视业务而定
        if (appointment.getStatus() == 1) {
            Appointment updateAppointment = new Appointment();
            updateAppointment.setId(appointment.getId());
            updateAppointment.setStatus(2); // 1-已就诊
            appointmentService.updateById(updateAppointment);
        }

        return baseMapper.selectDetailById(record.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRecord(Long doctorUserId, MedicalRecordUpdateDTO dto) {
        // 1. 验证医生身份
        Doctor doctor = doctorService.getByUserId(doctorUserId);
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }

        // 2. 查询病历
        MedicalRecord record = this.getById(dto.getId());
        if (record == null) {
            throw new BusinessException("病历不存在");
        }

        // 验证是否是该医生创建的病历
        if (!record.getDoctorId().equals(doctor.getId())) {
            throw new BusinessException("无权修改此病历");
        }

        // 3. 更新病历
        if (dto.getChiefComplaint() != null) {
            record.setChiefComplaint(dto.getChiefComplaint());
        }
        if (dto.getPresentIllness() != null) {
            record.setPresentIllness(dto.getPresentIllness());
        }
        if (dto.getPastHistory() != null) {
            record.setPastHistory(dto.getPastHistory());
        }
        if (dto.getAllergyHistory() != null) {
            record.setAllergyHistory(dto.getAllergyHistory());
        }
        if (dto.getPhysicalExam() != null) {
            record.setPhysicalExam(dto.getPhysicalExam());
        }
        if (dto.getDiagnosis() != null) {
            record.setDiagnosis(dto.getDiagnosis());
        }
        if (dto.getTreatmentPlan() != null) {
            record.setTreatmentPlan(dto.getTreatmentPlan());
        }
        if (dto.getPrescription() != null) {
            record.setPrescription(dto.getPrescription());
        }
        if (dto.getAdvice() != null) {
            record.setAdvice(dto.getAdvice());
        }

        this.updateById(record);
    }

    @Override
    public MedicalRecord getRecordDetail(Long id) {
        MedicalRecord record = baseMapper.selectDetailById(id);
        if (record == null) {
            throw new BusinessException("病历不存在");
        }
        return record;
    }

    @Override
    public MedicalRecord getByAppointmentId(Long appointmentId) {
        return baseMapper.selectByAppointmentId(appointmentId);
    }

    @Override
    public IPage<MedicalRecord> pagePatientRecords(Long patientId, Integer pageNum, Integer pageSize) {
        Page<MedicalRecord> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectPatientRecordPage(page, patientId);
    }

    @Override
    public IPage<MedicalRecord> pageUserAndMembersRecords(Long userId, Integer pageNum, Integer pageSize) {
        // 1. 查询当前用户的所有就诊人ID列表
        LambdaQueryWrapper<PatientMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PatientMember::getUserId, userId);
        wrapper.select(PatientMember::getId);

        java.util.List<PatientMember> members = patientMemberMapper.selectList(wrapper);
        java.util.List<Long> patientIds = members.stream()
                .map(PatientMember::getId)
                .collect(java.util.stream.Collectors.toList());

        // 2. 如果没有就诊人,返回空列表
        if (patientIds.isEmpty()) {
            return new Page<>(pageNum, pageSize);
        }

        // 3. 查询这些就诊人的所有病历
        Page<MedicalRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MedicalRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.in(MedicalRecord::getPatientId, patientIds);
        recordWrapper.orderByDesc(MedicalRecord::getCreateTime);

        IPage<MedicalRecord> recordPage = baseMapper.selectPage(page, recordWrapper);

        // 4. 填充关联信息(医生名称、科室名称等)
        recordPage.getRecords().forEach(record -> {
            MedicalRecord detailRecord = baseMapper.selectDetailById(record.getId());
            if (detailRecord != null) {
                record.setDoctorName(detailRecord.getDoctorName());
                record.setDeptName(detailRecord.getDeptName());
                record.setPatientName(detailRecord.getPatientName());
                record.setPatientPhone(detailRecord.getPatientPhone());
                record.setPatientIdCard(detailRecord.getPatientIdCard());
                record.setGender(detailRecord.getGender());
                record.setAge(detailRecord.getAge());
            }
        });

        return recordPage;
    }

    @Override
    public boolean checkRecordAccessPermission(Long userId, Long recordId) {
        // 1. 查询病历信息
        MedicalRecord record = this.getById(recordId);
        if (record == null) {
            return false;
        }

        // 2. 查询病历对应的就诊人
        PatientMember patient = patientMemberMapper.selectById(record.getPatientId());
        if (patient == null) {
            return false;
        }

        // 3. 验证就诊人是否属于当前用户
        return patient.getUserId().equals(userId);
    }

    @Override
    public IPage<MedicalRecord> pageDoctorRecords(Long doctorUserId, Integer pageNum, Integer pageSize,
            String patientName) {
        Doctor doctor = doctorService.getByUserId(doctorUserId);
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }

        Page<MedicalRecord> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectDoctorRecordPage(page, doctor.getId(), patientName);
    }

    @Override
    public IPage<MedicalRecord> pageRecords(Integer pageNum, Integer pageSize,
            String patientName, Long doctorId, Long deptId) {
        Page<MedicalRecord> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectRecordPage(page, patientName, doctorId, deptId);
    }

    /**
     * 生成病历号：BL + 日期 + 随机数
     */
    private String generateRecordNo() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "BL" + date + IdUtil.getSnowflakeNextIdStr().substring(10);
    }
}