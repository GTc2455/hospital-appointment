package com.hospital.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class FeedbackVO {
    private Long id;
    private Long userId;
    private String userName;
    private String userAvatar;
    private String type;
    private String content;
    private String images;
    private List<String> imageList;
    private String contact;
    private String deviceInfo;
    private String appVersion;
    private Integer status;
    private String statusText;
    private Integer priority;
    private String reply;
    private String replyUserName;
    private LocalDateTime replyTime;
    private LocalDateTime createTime;
}