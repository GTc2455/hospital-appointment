package com.hospital.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    /**
     * 上传通用文件
     * @param file 文件
     * @return 文件访问URL
     */
    String upload(MultipartFile file);
}