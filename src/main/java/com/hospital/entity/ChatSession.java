package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("chat_session")
@Schema(description = "聊天会话")
public class ChatSession {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "患者ID")
    private Long patientId;

    @Schema(description = "医生ID")
    private Long doctorId;

    @Schema(description = "最后一条消息")
    private String lastMessage;

    @Schema(description = "最后消息时间")
    private LocalDateTime lastTime;

    private LocalDateTime createTime;

    // 非数据库字段
    @TableField(exist = false)
    private String patientName;

    @TableField(exist = false)
    private String doctorName;



    @TableField(exist = false)
    @Schema(description = "对方的名字 (可能是医生名，也可能是患者名)")
    private String targetName;

    @TableField(exist = false)
    @Schema(description = "对方的头像")
    private String targetAvatar;

    @TableField(exist = false)
    @Schema(description = "对方的用户ID (用于发消息)")
    private Long targetId;

    @TableField(exist = false)
    @Schema(description = "未读消息数")
    private Integer unreadCount;
}