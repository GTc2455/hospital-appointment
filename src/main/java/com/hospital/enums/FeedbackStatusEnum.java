package com.hospital.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum  FeedbackStatusEnum {
        PENDING(0, "待处理"),
        PROCESSING(1, "处理中"),
        REPLIED(2, "已回复"),
        CLOSED(3, "已关闭");

        private final Integer code;
        private final String desc;
}