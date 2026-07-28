package com.hospital.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.Appointment;
import com.hospital.entity.PatientMember;
import com.hospital.entity.VisitFollowUp;
import com.hospital.mapper.AppointmentMapper;
import com.hospital.mapper.PatientMemberMapper;
import com.hospital.mapper.VisitFollowUpMapper;
import com.hospital.service.VisitFollowUpService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VisitFollowUpServiceImpl extends ServiceImpl<VisitFollowUpMapper, VisitFollowUp>
        implements VisitFollowUpService {

    private final AppointmentMapper appointmentMapper;
    private final PatientMemberMapper patientMemberMapper;

    @Override
    public IPage<VisitFollowUp> pageFollowUp(Integer pageNum, Integer pageSize, Long doctorId, Integer connectStatus) {
        Page<VisitFollowUp> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VisitFollowUp> wrapper = new LambdaQueryWrapper<>();

        if (connectStatus != null) {
            wrapper.eq(VisitFollowUp::getConnectStatus, connectStatus);
        }
        // 这里如果需要关联医生查询，可能需要联表，或者先在 appointment 表里查出 ids
        // 简单起见，暂不实现 doctorId 筛选，或者后续通过 XML 实现联表查询

        wrapper.orderByDesc(VisitFollowUp::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public IPage<Appointment> pagePendingFollowUp(Integer pageNum, Integer pageSize, LocalDate startDate,
            LocalDate endDate) {
        // 查询逻辑：
        // 1. appointment.status = 2 (已就诊)
        // 2. id NOT IN (select appoint_id from visit_follow_up)

        Page<Appointment> page = new Page<>(pageNum, pageSize);

        // 由于 MP 不支持直接的 NOT EXISTS 或 NOT IN 子查询构建（比较麻烦），
        // 这里可以用 XML 写 SQL，或者为了简单，演示用 EXISTS 逻辑
        // 但这里我们尽量用 MP 的自定义 SQL 或者 wrapper 组合

        // 简单实现：先查出已回访的预约ID (数据量大时会有性能问题，建议优化 SQL)
        /*
         * List<Object> followedAppointIds = this.listObjs(new
         * LambdaQueryWrapper<VisitFollowUp>()
         * .select(VisitFollowUp::getAppointId));
         * 
         * LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
         * wrapper.eq(Appointment::getStatus, 2); // 已就诊
         * if (startDate != null) {
         * wrapper.ge(Appointment::getAppointDate, startDate);
         * }
         * if (endDate != null) {
         * wrapper.le(Appointment::getAppointDate, endDate);
         * }
         * if (!followedAppointIds.isEmpty()) {
         * wrapper.notIn(Appointment::getId, followedAppointIds);
         * }
         */

        // 推荐：在 AppointmentMapper 中添加自定义 SQL
        return appointmentMapper.selectPendingFollowUp(page, startDate, endDate);
    }

    @Override
    public IPage<VisitFollowUp> pagePatientFollowUp(Long userId, Integer pageNum, Integer pageSize) {
        // 1. 查出用户所有的就诊人ID
        List<PatientMember> members = patientMemberMapper.selectList(
                new LambdaQueryWrapper<PatientMember>().eq(PatientMember::getUserId, userId));

        if (members == null || members.isEmpty()) {
            return new Page<>(pageNum, pageSize);
        }

        List<Long> patientIds = members.stream()
                .map(PatientMember::getId)
                .collect(Collectors.toList());

        // 2. 查询 visit_follow_up 中 patient_id 在列表中的
        Page<VisitFollowUp> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VisitFollowUp> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(VisitFollowUp::getPatientId, patientIds)
                .orderByDesc(VisitFollowUp::getCreateTime);

        return this.page(page, wrapper);
    }
}
