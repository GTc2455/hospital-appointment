package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.entity.Complaint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ComplaintMapper extends BaseMapper<Complaint> {

    /**
     * 分页查询投诉列表（管理员）
     */
    IPage<Complaint> selectComplaintPage(Page<Complaint> page,
                                         @Param("status") Integer status,
                                         @Param("doctorId") Long doctorId);
}