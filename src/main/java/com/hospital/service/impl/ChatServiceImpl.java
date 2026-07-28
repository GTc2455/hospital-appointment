package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hospital.entity.ChatMessage;
import com.hospital.entity.ChatSession;
import com.hospital.entity.Doctor;
import com.hospital.entity.User;
import com.hospital.mapper.ChatMessageMapper;
import com.hospital.mapper.ChatSessionMapper;
import com.hospital.mapper.UserMapper;
import com.hospital.service.ChatService;
import com.hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatSessionMapper sessionMapper;
    private final ChatMessageMapper messageMapper;
    private final DoctorService doctorService;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public ChatMessage saveMessage(Long senderId, Long receiverId, String content, Integer msgType) {
        // 获取或创建会话
        ChatSession session = getOrCreateSession(senderId, receiverId);

        // 保存消息
        ChatMessage message = new ChatMessage();
        message.setSessionId(session.getId());
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setMsgType(msgType != null ? msgType : 1);
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);

        // 更新会话
        session.setLastMessage(content.length() > 100 ? content.substring(0, 100) : content);
        session.setLastTime(LocalDateTime.now());
        sessionMapper.updateById(session);

        return message;
    }

    /**
     * 获取或创建会话
     */
    private ChatSession getOrCreateSession(Long userId1, Long userId2) {
        // 判断谁是患者谁是医生
        Long patientId, doctorId;
        Doctor doctor = doctorService.getOne(new LambdaQueryWrapper<Doctor>()
                .eq(Doctor::getUserId, userId1));

        if (doctor != null) {
            doctorId = doctor.getId();
            patientId = userId2;
        } else {
            doctor = doctorService.getOne(new LambdaQueryWrapper<Doctor>()
                    .eq(Doctor::getUserId, userId2));
            if (doctor != null) {
                doctorId = doctor.getId();
                patientId = userId1;
            } else {
                // 都不是医生，用较小ID作为patientId
                patientId = Math.min(userId1, userId2);
                doctorId = Math.max(userId1, userId2);
            }
        }

        // 查找现有会话
        ChatSession session = sessionMapper.selectOne(new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getPatientId, patientId)
                .eq(ChatSession::getDoctorId, doctorId));

        if (session == null) {
            session = new ChatSession();
            session.setPatientId(patientId);
            session.setDoctorId(doctorId);
            session.setCreateTime(LocalDateTime.now());
            sessionMapper.insert(session);
        }

        return session;
    }

    @Override
    public List<ChatSession> getSessionList(Long userId) {
        // 1. 判断当前用户是不是医生
        Doctor doctor = doctorService.getOne(new LambdaQueryWrapper<Doctor>()
                .eq(Doctor::getUserId, userId));

        // 2. 构建查询条件
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        if (doctor != null) {
            // 如果我是医生：查询 doctor_id = 我的医生ID
            wrapper.eq(ChatSession::getDoctorId, doctor.getId());
        } else {
            // 如果我是患者：查询 patient_id = 我的用户ID
            wrapper.eq(ChatSession::getPatientId, userId);
        }
        // 按时间倒序
        wrapper.orderByDesc(ChatSession::getLastTime);

        List<ChatSession> sessions = sessionMapper.selectList(wrapper);

        // 3. 填充详细信息 (对方名字、头像、未读数)
        for (ChatSession session : sessions) {
            if (doctor != null) {
                //我是医生 -> 对面是患者
                User patient = userMapper.selectById(session.getPatientId());
                if (patient != null) {
                    session.setTargetName(patient.getRealName() != null ? patient.getRealName() : patient.getUsername());
                    session.setTargetAvatar(patient.getAvatar()); // 假设 User 有头像字段
                    session.setTargetId(patient.getId()); // 对方的用户ID
                }
            } else {
                //我是患者 -> 对面是医生
                Doctor doc = doctorService.getById(session.getDoctorId());
                if (doc != null) {
                    session.setTargetName(doc.getName());
                    session.setTargetAvatar(doc.getPhoto());
                    session.setTargetId(doc.getUserId()); // 对方的用户ID (注意是 UserId)
                }
            }

            // 查未读消息数 (接收者是我，且未读)
            Long count = messageMapper.selectCount(new LambdaQueryWrapper<ChatMessage>()
                    .eq(ChatMessage::getSessionId, session.getId())
                    .eq(ChatMessage::getReceiverId, userId)
                    .eq(ChatMessage::getIsRead, 0));
            session.setUnreadCount(count.intValue());
        }

        return sessions;
    }

    @Override
    public List<ChatMessage> getMessageList(Long userId, Long otherUserId, Long lastId, Integer size) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<ChatMessage>()
                .and(w -> w
                        .eq(ChatMessage::getSenderId, userId).eq(ChatMessage::getReceiverId, otherUserId)
                        .or()
                        .eq(ChatMessage::getSenderId, otherUserId).eq(ChatMessage::getReceiverId, userId))
                .orderByDesc(ChatMessage::getId);

        if (lastId != null) {
            wrapper.lt(ChatMessage::getId, lastId);
        }

        wrapper.last("LIMIT " + (size != null ? size : 20));

        return messageMapper.selectList(wrapper);
    }

//    @Override
//    public void markAsRead(Long userId, Long otherUserId) {
//        messageMapper.markAsRead(userId, otherUserId);
//    }

    @Override
    public void markAsRead(Long userId, Long otherUserId) {
        // 逻辑：把 发送者是 otherUserId (对方) 且 接收者是 userId (我) 的消息，状态改为 1

        // 方式 1：使用 Mybatis-Plus 的 UpdateWrapper (推荐，最稳)
        ChatMessage updateMsg = new ChatMessage();
        updateMsg.setIsRead(1);

        messageMapper.update(updateMsg, new LambdaUpdateWrapper<ChatMessage>()
                .eq(ChatMessage::getSenderId, otherUserId)   // ❗关键：发送者是对方
                .eq(ChatMessage::getReceiverId, userId)      // ❗关键：接收者是我
                .eq(ChatMessage::getIsRead, 0));             // 只更新未读的
    }

    @Override
    public int getUnreadCount(Long userId) {
        return messageMapper.selectCount(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getReceiverId, userId)
                .eq(ChatMessage::getIsRead, 0)).intValue();
    }
}