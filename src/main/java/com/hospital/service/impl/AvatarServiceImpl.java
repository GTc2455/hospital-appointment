package com.hospital.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.hospital.common.exception.BusinessException;
import com.hospital.config.UploadConfig;
import com.hospital.service.AvatarService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AvatarServiceImpl implements AvatarService {

    private final UploadConfig uploadConfig;

    private static final List<String> ALLOWED_TYPES = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");

    @Override
    public String uploadAvatar(MultipartFile file) {
        // 1. 校验文件
        validateFile(file);

        // 2. 生成文件名和路径
        String originalName = file.getOriginalFilename();
        String extension = getExtension(originalName);
        String newFileName = IdUtil.fastSimpleUUID() + "." + extension;

        // 按日期分目录
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String relativePath = datePath + "/" + newFileName;

        // 3. 获取绝对路径
        Path basePath = getAbsoluteUploadPath();
        Path fullPath = basePath.resolve(relativePath);

        // 4. 创建目录并保存文件
        try {
            // 创建父目录
            Files.createDirectories(fullPath.getParent());

            // 使用 Files.copy 保存文件（避免 transferTo 的相对路径问题）
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, fullPath, StandardCopyOption.REPLACE_EXISTING);
            }

            log.info("头像上传成功: {}", fullPath);

        } catch (IOException e) {
            log.error("头像上传失败", e);
            throw new BusinessException("头像上传失败，请重试");
        }

        // 5. 返回访问URL
        return uploadConfig.getAvatarDomain() + "/" + relativePath;
    }

    @Override
    public void deleteAvatar(String avatarUrl) {
        if (StrUtil.isBlank(avatarUrl)) {
            return;
        }

        try {
            String domain = uploadConfig.getAvatarDomain();
            if (avatarUrl.startsWith(domain)) {
                String relativePath = avatarUrl.substring(domain.length());
                if (relativePath.startsWith("/")) {
                    relativePath = relativePath.substring(1);
                }
                Path filePath = getAbsoluteUploadPath().resolve(relativePath);

                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                    log.info("删除旧头像: {}", filePath);
                }
            }
        } catch (Exception e) {
            log.warn("删除头像失败: {}", avatarUrl, e);
        }
    }

    /**
     * 获取上传目录的绝对路径
     */
    private Path getAbsoluteUploadPath() {
        String configPath = uploadConfig.getAvatarPath();
        Path path = Paths.get(configPath);

        // 如果是相对路径，转换为绝对路径（相对于项目根目录）
        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir"), configPath);
        }

        return path.normalize();
    }

    /**
     * 校验文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的头像");
        }

        if (file.getSize() > uploadConfig.getAvatarMaxSize()) {
            throw new BusinessException("头像大小不能超过2MB");
        }

        String extension = getExtension(file.getOriginalFilename());
        if (!ALLOWED_TYPES.contains(extension.toLowerCase())) {
            throw new BusinessException("仅支持 jpg、png、gif 格式的图片");
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getExtension(String fileName) {
        if (StrUtil.isBlank(fileName) || !fileName.contains(".")) {
            return "jpg";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
}