package com.hospital.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.hospital.common.exception.BusinessException;
import com.hospital.config.UploadConfig;
import com.hospital.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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
public class FileServiceImpl implements FileService {

    private final UploadConfig uploadConfig;

    // 允许的图片格式
    private static final List<String> ALLOWED_TYPES = Arrays.asList("jpg", "jpeg", "png", "gif", "webp", "svg");

    @Override
    public String upload(MultipartFile file) {
        // 1. 校验文件
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        String originalName = file.getOriginalFilename();
        String extension = getExtension(originalName);
        if (!ALLOWED_TYPES.contains(extension.toLowerCase())) {
            throw new BusinessException("不支持的文件格式，仅支持图片上传");
        }

        // 2. 生成新文件名 (UUID.扩展名)
        String newFileName = IdUtil.fastSimpleUUID() + "." + extension;

        // 3. 生成按日期分类的路径 (例如: 2023/10/24/uuid.png)
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String relativePath = datePath + "/" + newFileName;

        // 4. 获取绝对存储路径
        Path basePath = getAbsoluteUploadPath();
        Path fullPath = basePath.resolve(relativePath);

        // 5. 保存文件
        try {
            Files.createDirectories(fullPath.getParent());
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, fullPath, StandardCopyOption.REPLACE_EXISTING);
            }
            log.info("文件上传成功: {}", fullPath);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException("文件上传失败，请重试");
        }

        // 6. 返回完整的访问URL
        return uploadConfig.getCommonDomain() + "/" + relativePath;
    }

    private Path getAbsoluteUploadPath() {
        String configPath = uploadConfig.getCommonPath();
        Path path = Paths.get(configPath);
        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir"), configPath);
        }
        return path.normalize();
    }

    private String getExtension(String fileName) {
        if (StrUtil.isBlank(fileName) || !fileName.contains(".")) {
            return "jpg";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
}