package com.hospital.service;

import org.springframework.web.multipart.MultipartFile;

public interface AvatarService {

    /**
     * 上传头像
     * @param file 图片文件
     * @return 头像访问URL
     */
    String uploadAvatar(MultipartFile file);

    /**
     * 删除头像
     * @param avatarUrl 头像URL
     */
    void deleteAvatar(String avatarUrl);
}