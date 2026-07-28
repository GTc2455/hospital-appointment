package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("chat_message")
@Schema(description = "聊天消息")
public class ChatMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "发送者ID")
    private Long senderId;

    @Schema(description = "接收者ID")
    private Long receiverId;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息类型：1-文本，2-图片")
    private Integer msgType;

    @Schema(description = "是否已读")
    private Integer isRead;

    private LocalDateTime createTime;

    // 非数据库字段
    @TableField(exist = false)
    private String senderName;
}