package com.hospital.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射逻辑：
        // 当访问 URL 包含 /upload/avatar/** 时
        // 去本地硬盘的 D:/2026/hospital-appointment/upload/avatar/ 目录下找文件

        registry.addResourceHandler("/upload/avatar/**")
                .addResourceLocations("file:D:/2026/hospital-appointment/upload/avatar/");
    }
}