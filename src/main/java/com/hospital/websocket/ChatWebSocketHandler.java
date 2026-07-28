package com.hospital.websocket;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.json.JSONUtil;
import com.hospital.dto.ChatMessageDTO;
import com.hospital.entity.ChatMessage;
import com.hospital.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ChatService chatService;

    /**
     * 在线用户连接池：userId -> session
     */
    private static final Map<Long, WebSocketSession> ONLINE_USERS = new ConcurrentHashMap<>();

    /**
     * 连接建立
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = getUserId(session);
        if (userId == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE);
            return;
        }

        ONLINE_USERS.put(userId, session);
        log.info("用户上线: {}, 当前在线人数: {}", userId, ONLINE_USERS.size());

        // 发送未读消息数
        int unreadCount = chatService.getUnreadCount(userId);
        sendMessage(session, Map.of(
                "type", "UNREAD_COUNT",
                "count", unreadCount,
                "userId", userId
        ));
    }

    /**
     * 收到消息
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Long userId = getUserId(session);
        if (userId == null) return;

        ChatMessageDTO dto = JSONUtil.toBean(message.getPayload(), ChatMessageDTO.class);
        if (dto == null || dto.getType() == null) return;

        switch (dto.getType()) {
            case "CHAT":
                handleChatMessage(userId, dto);
                break;
            case "READ":
                // 这里约定：dto.receiverId 传的是对方 userId
                handleReadMessage(userId, dto.getReceiverId());
                break;
            default:
                break;
        }
    }

    /**
     * 处理聊天消息
     */
    private void handleChatMessage(Long senderId, ChatMessageDTO dto) {
        if (dto.getReceiverId() == null) return;

        // 1. 保存消息到数据库
        ChatMessage chatMessage = chatService.saveMessage(
                senderId,
                dto.getReceiverId(),
                dto.getContent(),
                dto.getMsgType()
        );

        // 2. 构建响应消息（✅关键：补 receiverId）
        Map<String, Object> response = new HashMap<>();
        response.put("type", "CHAT");
        response.put("messageId", chatMessage.getId());
        response.put("senderId", senderId);
        response.put("receiverId", dto.getReceiverId()); // ✅ 新增：让前端准确归属会话
        response.put("content", dto.getContent());
        response.put("msgType", dto.getMsgType());
        response.put("createTime", chatMessage.getCreateTime().toString());

        // 3. 推送给接收者（如果在线）
        WebSocketSession receiverSession = ONLINE_USERS.get(dto.getReceiverId());
        if (receiverSession != null && receiverSession.isOpen()) {
            sendMessage(receiverSession, response);
        } else {
            log.info("接收者 {} 不在线，未推送", dto.getReceiverId());
        }

        // 4. 回显给发送者（用于前端确认发送成功）
        WebSocketSession senderSession = ONLINE_USERS.get(senderId);
        if (senderSession != null && senderSession.isOpen()) {
            sendMessage(senderSession, response);
        }
    }

    /**
     * 处理已读回执
     */
    private void handleReadMessage(Long userId, Long otherUserId) {
        if (otherUserId == null) return;

        chatService.markAsRead(userId, otherUserId);

        // （可选）给自己一个已读确认，前端不处理也没关系
        WebSocketSession me = ONLINE_USERS.get(userId);
        if (me != null && me.isOpen()) {
            sendMessage(me, Map.of(
                    "type", "READ_ACK",
                    "userId", userId,
                    "otherUserId", otherUserId
            ));
        }
    }

    /**
     * 连接关闭
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = getUserId(session);
        if (userId != null) {
            ONLINE_USERS.remove(userId);
            log.info("用户下线: {}, 当前在线人数: {}", userId, ONLINE_USERS.size());
        }
    }

    /**
     * 发送消息
     */
    private void sendMessage(WebSocketSession session, Object message) {
        try {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(JSONUtil.toJsonStr(message)));
            }
        } catch (IOException e) {
            log.error("发送消息失败", e);
        }
    }

    /**
     * 获取 userId：从 ws://.../ws/chat?token=xxx 里解析 token 并鉴权
     * 自动去除 Bearer 前缀
     */
    private Long getUserId(WebSocketSession session) {
        try {
            String query = session.getUri() != null ? session.getUri().getQuery() : null;
            if (query == null || query.isEmpty()) return null;

            String token = null;
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                String[] keyVal = pair.split("=");
                if (keyVal.length == 2 && "token".equals(keyVal[0])) {
                    token = keyVal[1];
                    break;
                }
            }
            if (token == null || token.isBlank()) return null;

            // URL 解码
            token = URLDecoder.decode(token, StandardCharsets.UTF_8);

            // 去 Bearer 前缀
            if (token.toLowerCase().startsWith("bearer ")) {
                token = token.substring(7).trim();
            }

            log.info("WebSocket 解析到的纯Token: {}", token);

            Object loginId = StpUtil.getLoginIdByToken(token);
            if (loginId != null) {
                return Long.parseLong(loginId.toString());
            }
            log.warn("WebSocket 鉴权失败: Token 无效或过期: {}", token);
        } catch (Exception e) {
            log.error("WebSocket 获取用户ID发生异常", e);
        }
        return null;
    }

    /**
     * 判断用户是否在线
     */
    public static boolean isOnline(Long userId) {
        return ONLINE_USERS.containsKey(userId);
    }
}