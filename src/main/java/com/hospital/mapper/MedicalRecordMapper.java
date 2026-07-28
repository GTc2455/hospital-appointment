package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.entity.MedicalRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MedicalRecordMapper extends BaseMapper<MedicalRecord> {

    /**
     * 根据ID查询详情（包含关联信息）
     */
    MedicalRecord selectDetailById(@Param("id") Long id);

    /**
     * 根据预约ID查询病历
     */
    MedicalRecord selectByAppointmentId(@Param("appointmentId") Long appointmentId);

    /**
     * 分页查询病历（患者端）
     */
    IPage<MedicalRecord> selectPatientRecordPage(Page<MedicalRecord> page,
                                                 @Param("patientId") Long patientId);

    /**
     * 分页查询病历（医生端）
     */
    IPage<MedicalRecord> selectDoctorRecordPage(Page<MedicalRecord> page,
                                                @Param("doctorId") Long doctorId,
                                                @Param("patientName") String patientName);

    /**
     * 分页查询病历（管理端）
     */
    IPage<MedicalRecord> selectRecordPage(Page<MedicalRecord> page,
                                          @Param("patientName") String patientName,
                                          @Param("doctorId") Long doctorId,
                                          @Param("deptId") Long deptId);
}