package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.dto.MedicalRecordDTO;
import com.hospital.dto.MedicalRecordUpdateDTO;
import com.hospital.entity.MedicalRecord;

public interface MedicalRecordService extends IService<MedicalRecord> {

    /**
     * 创建病历（医生端）
     */
    MedicalRecord createRecord(Long doctorUserId, MedicalRecordDTO dto);

    /**
     * 更新病历（医生端）
     */
    void updateRecord(Long doctorUserId, MedicalRecordUpdateDTO dto);

    /**
     * 查询病历详情
     */
    MedicalRecord getRecordDetail(Long id);

    /**
     * 根据预约ID查询病历
     */
    MedicalRecord getByAppointmentId(Long appointmentId);

    /**
     * 患者查看自己的病历列表
     */
    IPage<MedicalRecord> pagePatientRecords(Long patientId, Integer pageNum, Integer pageSize);

    /**
     * 查询用户及其就诊人的病历列表（包含当前用户和所有就诊人的病历）
     */
    IPage<MedicalRecord> pageUserAndMembersRecords(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 验证用户是否有权限访问指定病历（病历属于用户本人或其就诊人）
     */
    boolean checkRecordAccessPermission(Long userId, Long recordId);

    /**
     * 医生查看自己填写的病历列表
     */
    IPage<MedicalRecord> pageDoctorRecords(Long doctorUserId, Integer pageNum, Integer pageSize,
            String patientName);

    /**
     * 管理员查看病历列表
     */
    IPage<MedicalRecord> pageRecords(Integer pageNum, Integer pageSize,
            String patientName, Long doctorId, Long deptId);
}