package com.hospital.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.exception.BusinessException;
import com.hospital.dto.ComplaintDTO;
import com.hospital.dto.ComplaintHandleDTO;
import com.hospital.entity.Complaint;
import com.hospital.entity.Doctor;
import com.hospital.mapper.ComplaintMapper;
import com.hospital.service.ComplaintService;
import com.hospital.service.DepartmentService;
import com.hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl extends ServiceImpl<ComplaintMapper, Complaint>
        implements ComplaintService {

    private final DoctorService doctorService;
    private final DepartmentService departmentService;

    @Override
    @Transactional
    public void submitComplaint(ComplaintDTO dto) {
        // 查询医生信息
        Doctor doctor = doctorService.getById(dto.getDoctorId());
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }

        // 查询科室名称
        String deptName = departmentService.getById(doctor.getDeptId()).getName();

        // 创建投诉
        Complaint complaint = new Complaint();
        complaint.setComplaintNo(generateComplaintNo());
        complaint.setDoctorId(dto.getDoctorId());
        complaint.setDeptId(doctor.getDeptId());
        complaint.setDoctorName(doctor.getName());
        complaint.setDeptName(deptName);
        complaint.setReason(dto.getReason());
        complaint.setContactPhone(dto.getContactPhone());
        complaint.setIsAnonymous(dto.getIsAnonymous() != null ? dto.getIsAnonymous() : 0);
        complaint.setStatus(0);
        complaint.setCreateTime(LocalDateTime.now());

        // 如果不是匿名，记录投诉人ID
        if (complaint.getIsAnonymous() == 0) {
            try {
                complaint.setPatientId(StpUtil.getLoginIdAsLong());
            } catch (Exception e) {
                // 未登录但非匿名，设为匿名
                complaint.setIsAnonymous(1);
            }
        }

        this.save(complaint);
    }

    @Override
    public IPage<Complaint> myComplaints(Integer pageNum, Integer pageSize) {
        Long patientId = StpUtil.getLoginIdAsLong();
        Page<Complaint> page = new Page<>(pageNum, pageSize);

        return this.page(page, new LambdaQueryWrapper<Complaint>()
                .eq(Complaint::getPatientId, patientId)
                .orderByDesc(Complaint::getCreateTime));
    }

    @Override
    public IPage<Complaint> pageComplaint(Integer pageNum, Integer pageSize, Integer status, Long doctorId) {
        Page<Complaint> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectComplaintPage(page, status, doctorId);
    }

    @Override
    @Transactional
    public void handleComplaint(ComplaintHandleDTO dto) {
        Complaint complaint = this.getById(dto.getId());
        if (complaint == null) {
            throw new BusinessException("投诉记录不存在");
        }

        if (complaint.getStatus() >= 2) {
            throw new BusinessException("该投诉已处理");
        }

        // 状态校验
        if (dto.getStatus() != 2 && dto.getStatus() != 3) {
            throw new BusinessException("状态值不正确");
        }

        complaint.setStatus(dto.getStatus());
        complaint.setHandleResult(dto.getHandleResult());
        complaint.setHandleBy(StpUtil.getLoginIdAsLong());
        complaint.setHandleTime(LocalDateTime.now());

        this.updateById(complaint);
    }

    @Override
    public Complaint getComplaintDetail(Long id) {
        return this.getById(id);
    }

    private String generateComplaintNo() {
        return "TS" + IdUtil.getSnowflakeNextIdStr();
    }
}