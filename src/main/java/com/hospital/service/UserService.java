package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.dto.LoginDTO;
import com.hospital.dto.DoctorRegisterDTO;
import com.hospital.dto.RegisterDTO;
import com.hospital.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {

    /**
     * 用户登录
     */
    Map<String, Object> login(LoginDTO loginDTO);

    /**
     * 用户注册
     */
    void register(RegisterDTO registerDTO);

    /**
     * 医生注册
     */
    void registerDoctor(DoctorRegisterDTO registerDTO);


    /**
     * 获取当前登录用户信息
     */
    User getCurrentUser();

    /**
     * 获取系统用户分页列表
     */
    IPage<User> getSysUserPage(Page<User> page, String username);

    /**
     * 修改密码
     */
    void updatePassword(String oldPassword, String newPassword);
}