package com.hospital.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.hospital.common.result.Result;
import com.hospital.entity.ChatMessage;
import com.hospital.entity.ChatSession;
import com.hospital.service.ChatService;
import com.hospital.websocket.ChatWebSocketHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@Tag(name = "聊天管理", description = "在线聊天相关接口")
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/send")
    @Operation(summary = "发送消息")
    public Result<Void> sendMessage(@RequestBody ChatMessage dto) {
        long senderId = StpUtil.getLoginIdAsLong();

        // 1. 存入数据库 (复用 Service 逻辑)
        ChatMessage msg = chatService.saveMessage(senderId, dto.getReceiverId(), dto.getContent(), dto.getMsgType());

        // 2. (可选) 尝试通过 WebSocket 推送给接收方，实现实时通知
        // 这一步如果为了省事可以不做，只存库。前端收不到推送没关系，接收方刷新列表就能看到了。
        // 如果想做完美，需要在 Handler 里暴露静态方法发送消息：
        // ChatWebSocketHandler.sendToUser(dto.getReceiverId(), msg);

        return Result.success();
    }

    @GetMapping("/sessions")
    @Operation(summary = "获取会话列表")
    public Result<List<ChatSession>> getSessions() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(chatService.getSessionList(userId));
    }

    @GetMapping("/messages/{otherUserId}")
    @Operation(summary = "获取聊天记录")
    public Result<List<ChatMessage>> getMessages(
            @PathVariable Long otherUserId,
            @RequestParam(required = false) Long lastId,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(chatService.getMessageList(userId, otherUserId, lastId, size));
    }

    @PostMapping("/read/{otherUserId}")
    @Operation(summary = "标记消息已读")
    public Result<Void> markRead(@PathVariable Long otherUserId) {
        Long userId = StpUtil.getLoginIdAsLong();
        chatService.markAsRead(userId, otherUserId);
        return Result.success();
    }

    @GetMapping("/unread")
    @Operation(summary = "获取未读消息数")
    public Result<Integer> getUnreadCount() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(chatService.getUnreadCount(userId));
    }

    @GetMapping("/online/{userId}")
    @Operation(summary = "检查用户是否在线")
    public Result<Map<String, Object>> checkOnline(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("online", ChatWebSocketHandler.isOnline(userId));
        return Result.success(result);
    }
}