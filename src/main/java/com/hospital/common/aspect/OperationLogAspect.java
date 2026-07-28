package com.hospital.common.aspect;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.json.JSONUtil;
import com.hospital.common.annotation.OperationLog;
import com.hospital.entity.SysLog;
import com.hospital.entity.User;
import com.hospital.service.SysLogService;
import com.hospital.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final SysLogService sysLogService;
    private final UserService userService;

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long startTime = System.currentTimeMillis();

        SysLog sysLog = new SysLog();
        sysLog.setModule(operationLog.module());
        sysLog.setOperation(operationLog.operation());
        sysLog.setMethod(joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName());
        sysLog.setCreateTime(LocalDateTime.now());

        // 获取请求信息
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                sysLog.setIp(JakartaServletUtil.getClientIP(request));
            }
        } catch (Exception e) {
            log.warn("获取请求信息失败", e);
        }

        // 获取用户信息
        try {
            if (StpUtil.isLogin()) {
                Long userId = StpUtil.getLoginIdAsLong();
                sysLog.setUserId(userId);
                User user = userService.getById(userId);
                if (user != null) {
                    sysLog.setUsername(user.getUsername());
                }
            }
        } catch (Exception e) {
            log.warn("获取用户信息失败", e);
        }

        // 记录请求参数
        if (operationLog.saveParams()) {
            try {
                Object[] args = joinPoint.getArgs();
                String params = JSONUtil.toJsonStr(args);
                sysLog.setParams(StrUtil.sub(params, 0, 2000));
            } catch (Exception e) {
                log.warn("记录请求参数失败", e);
            }
        }

        Object result = null;
        try {
            result = joinPoint.proceed();
            sysLog.setStatus(1);

            // 记录返回结果
            if (operationLog.saveResult() && result != null) {
                String resultStr = JSONUtil.toJsonStr(result);
                sysLog.setResult(StrUtil.sub(resultStr, 0, 2000));
            }
        } catch (Throwable e) {
            sysLog.setStatus(0);
            sysLog.setErrorMsg(StrUtil.sub(e.getMessage(), 0, 2000));
            throw e;
        } finally {
            sysLog.setDuration(System.currentTimeMillis() - startTime);
            // 异步保存日志
            sysLogService.asyncSaveLog(sysLog);
        }

        return result;
    }
}