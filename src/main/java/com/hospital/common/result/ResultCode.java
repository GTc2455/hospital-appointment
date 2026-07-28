package com.hospital.common.result;

import lombok.Getter;

@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),

    // 认证相关 1000-1999
    UNAUTHORIZED(1001, "未登录或登录已过期"),
    FORBIDDEN(1002, "无权限访问"),
    USERNAME_PASSWORD_ERROR(1003, "用户名或密码错误"),
    ACCOUNT_DISABLED(1004, "账户已被禁用"),
    USERNAME_EXISTS(1005, "用户名已存在"),
    PHONE_EXISTS(1006, "手机号已被注册"),
    DOCTOR_ALREADY_EXISTS(1007, "该用户已是医生"),

    // 参数校验 2000-2999
    PARAM_ERROR(2001, "参数错误"),
    PARAM_MISSING(2002, "缺少必要参数"),

    // 业务错误 3000-3999
    DEPARTMENT_NOT_FOUND(3001, "科室不存在"),
    DOCTOR_NOT_FOUND(3002, "医生不存在"),
    SCHEDULE_NOT_FOUND(3003, "排班不存在"),
    SCHEDULE_FULL(3004, "该时段已约满"),
    APPOINTMENT_NOT_FOUND(3005, "预约记录不存在"),
    APPOINTMENT_ALREADY_EXISTS(3006, "已有相同预约"),
    APPOINTMENT_CANNOT_CANCEL(3007, "该预约无法取消"),
    USER_NOT_FOUND(3008, "用户不存在");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}