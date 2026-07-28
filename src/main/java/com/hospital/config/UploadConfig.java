package com.hospital.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Data
@Configuration
@ConfigurationProperties(prefix = "upload")
public class UploadConfig implements WebMvcConfigurer {

    private String avatarPath = "./upload/avatar";
    private String avatarDomain = "http://localhost:8080/upload/avatar";
    private Long avatarMaxSize = 2097152L;

    // ✅ 新增：通用文件（图标/Banner/封面）配置
    private String commonPath = "./upload/common";
    private String commonDomain = "http://localhost:8088/upload/common";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 1. 头像映射
        String avatarAbsolutePath = getAbsolutePath(avatarPath);
        registry.addResourceHandler("/upload/avatar/**")
                .addResourceLocations("file:" + avatarAbsolutePath + "/");

        // ✅ 2. 新增：通用文件映射
        String commonAbsolutePath = getAbsolutePath(commonPath);
        registry.addResourceHandler("/upload/common/**")
                .addResourceLocations("file:" + commonAbsolutePath + "/");
    }

    /**
     * 获取绝对路径
     */
    /**
     * 获取绝对路径工具方法
     */
    private String getAbsolutePath(String pathStr) {
        Path path = Paths.get(pathStr);
        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir"), pathStr);
        }
        return path.normalize().toString().replace("\\", "/");
    }
}