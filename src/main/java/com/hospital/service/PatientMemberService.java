package com.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.PatientMember;
import java.util.List;

public interface PatientMemberService extends IService<PatientMember> {
    /**
     * 获取当前用户的就诊人列表
     */
    List<PatientMember> getMyMembers(Long userId);

    /**
     * 添加就诊人
     */
    boolean addMember(Long userId, PatientMember member);

    /**
     * 删除就诊人
     */
    boolean deleteMember(Long userId, Long memberId);
}