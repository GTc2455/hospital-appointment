package com.hospital.common.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    /**
     * 模块
     */
    String module() default "";

    /**
     * 操作
     */
    String operation() default "";

    /**
     * 是否记录请求参数
     */
    boolean saveParams() default true;

    /**
     * 是否记录返回结果
     */
    boolean saveResult() default false;
}