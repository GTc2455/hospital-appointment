package com.hospital.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 登录校验 -- 排除不需要登录的接口
            SaRouter.match("/**")
                    .notMatch(
                            "/auth/login",
                            "/auth/register",
                            "/auth/doctor/register",
                            "/doc.html",
                            "/webjars/**",
                            "/swagger-resources/**",
                            "/v3/api-docs/**",
                            "/favicon.ico",
                            // 公开接口
                            "/department/list",
                            "/doctor/list",
                            "/schedule/available/**",
                            "/pay/wechat/notify",
                            "/pay/alipay/notify",
                            "/upload/**"
                    )
                    .check(r -> StpUtil.checkLogin());

            // 管理员接口权限校验
//            SaRouter.match("/admin/**", r -> StpUtil.checkRole("ADMIN"));
            SaRouter.match("/admin/**", r -> StpUtil.checkRoleOr("ADMIN", "SUPER_ADMIN"));
        })).addPathPatterns("/**");
    }
}