package com.hospital.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FeedbackTypeEnum {
    SUGGESTION("功能建议"),
    BUG("BUG反馈"),
    PERFORMANCE("性能问题"),
    SERVICE("服务态度"),
    OTHER("其他");

    private final String desc;
}

