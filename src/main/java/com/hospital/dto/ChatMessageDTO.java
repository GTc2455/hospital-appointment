package com.hospital.dto;

import lombok.Data;

@Data
public class ChatMessageDTO {

    /**
     * 消息类型：CHAT-聊天消息，READ-已读回执，ONLINE-上线通知
     */
    private String type;

    /**
     * 接收者ID
     */
    private Long receiverId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息类型：1-文本，2-图片
     */
    private Integer msgType = 1;
}