package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.dto.ComplaintDTO;
import com.hospital.dto.ComplaintHandleDTO;
import com.hospital.entity.Complaint;

public interface ComplaintService extends IService<Complaint> {

    /**
     * 提交投诉
     */
    void submitComplaint(ComplaintDTO dto);

    /**
     * 我的投诉列表
     */
    IPage<Complaint> myComplaints(Integer pageNum, Integer pageSize);

    /**
     * 分页查询投诉（管理员）
     */
    IPage<Complaint> pageComplaint(Integer pageNum, Integer pageSize, Integer status, Long doctorId);

    /**
     * 处理投诉
     */
    void handleComplaint(ComplaintHandleDTO dto);

    /**
     * 查询投诉详情
     */
    Complaint getComplaintDetail(Long id);
}