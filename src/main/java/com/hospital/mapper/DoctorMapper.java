package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.entity.Doctor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DoctorMapper extends BaseMapper<Doctor> {

    /**
     * 分页查询医生列表（包含科室名称）
     */
    IPage<Doctor> selectDoctorPage(Page<Doctor> page,
                                   @Param("deptId") Long deptId,
                                   @Param("name") String name);

    /**
     * 根据ID查询医生详情（包含科室名称）
     */
    Doctor selectDoctorById(@Param("id") Long id);
}