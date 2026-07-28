package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.exception.BusinessException;
import com.hospital.entity.PatientMember;
import com.hospital.mapper.PatientMemberMapper;
import com.hospital.service.PatientMemberService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PatientMemberServiceImpl extends ServiceImpl<PatientMemberMapper, PatientMember> implements PatientMemberService {

    @Override
    public List<PatientMember> getMyMembers(Long userId) {
        return list(new LambdaQueryWrapper<PatientMember>()
                .eq(PatientMember::getUserId, userId)
                .orderByDesc(PatientMember::getIsDefault) // 默认就诊人排前面
                .orderByDesc(PatientMember::getCreateTime));
    }

    @Override
    public boolean addMember(Long userId, PatientMember member) {
        member.setUserId(userId);
        // 如果是第一个添加的，设为默认
        long count = count(new LambdaQueryWrapper<PatientMember>().eq(PatientMember::getUserId, userId));
        if (count == 0) {
            member.setIsDefault(1);
        }
        return save(member);
    }

    @Override
    public boolean deleteMember(Long userId, Long memberId) {
        // 1. 校验归属权
        PatientMember member = this.getById(memberId);
        if (member == null) {
            return true; // 本来就不存在，视为删除成功
        }
        if (!member.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该就诊人");
        }

        // 2. 执行逻辑删除
        return this.removeById(memberId);
    }
}