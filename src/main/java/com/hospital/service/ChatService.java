package com.hospital.service;

import com.hospital.entity.ChatMessage;
import com.hospital.entity.ChatSession;

import java.util.List;

public interface ChatService {

    /**
     * 保存消息
     */
    ChatMessage saveMessage(Long senderId, Long receiverId, String content, Integer msgType);

    /**
     * 获取会话列表
     */
    List<ChatSession> getSessionList(Long userId);

    /**
     * 获取聊天记录
     */
    List<ChatMessage> getMessageList(Long userId, Long otherUserId, Long lastId, Integer size);

    /**
     * 标记已读
     */
    void markAsRead(Long userId, Long otherUserId);

    /**
     * 获取未读消息数
     */
    int getUnreadCount(Long userId);
}