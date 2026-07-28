package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.Appointment;
import com.hospital.entity.VisitFollowUp;

import java.time.LocalDate;

public interface VisitFollowUpService extends IService<VisitFollowUp> {

    /**
     * 分页查询回访记录 (管理员)
     */
    IPage<VisitFollowUp> pageFollowUp(Integer pageNum, Integer pageSize, Long doctorId, Integer connectStatus);

    /**
     * 分页查询待回访的预约 (管理员)
     * 规则：已就诊(status=2) 且 未有过回访记录
     */
    IPage<Appointment> pagePendingFollowUp(Integer pageNum, Integer pageSize, LocalDate startDate, LocalDate endDate);

    /**
     * 查询我的回访记录 (患者)
     */
    IPage<VisitFollowUp> pagePatientFollowUp(Long userId, Integer pageNum, Integer pageSize);
}
