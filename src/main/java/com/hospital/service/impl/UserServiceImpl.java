package com.hospital.service.impl;

import cn.dev33.satoken.secure.BCrypt;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.exception.BusinessException;
import com.hospital.common.result.ResultCode;
import com.hospital.dto.DoctorRegisterDTO;
import com.hospital.dto.LoginDTO;
import com.hospital.dto.RegisterDTO;
import com.hospital.entity.Doctor;
import com.hospital.entity.SysRole;
import com.hospital.entity.User;
import com.hospital.entity.SysUserRole;
import com.hospital.mapper.SysRoleMapper;
import com.hospital.mapper.UserMapper;
import com.hospital.mapper.SysUserRoleMapper;
import com.hospital.service.DoctorService;
import com.hospital.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final SysUserRoleMapper sysUserRoleMapper;

    private final SysRoleMapper sysRoleMapper;

    private final DoctorService doctorService;


    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        // 查询用户
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, loginDTO.getUsername()));

        if (user == null) {
            throw new BusinessException(ResultCode.USERNAME_PASSWORD_ERROR);
        }

        // 验证密码
//        String encryptPassword = DigestUtil.md5Hex(loginDTO.getPassword());
//        if (!encryptPassword.equals(user.getPassword())) {
//            throw new BusinessException(ResultCode.USERNAME_PASSWORD_ERROR);
//        }

        if (!BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USERNAME_PASSWORD_ERROR);
        }


        // 检查状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 登录
        StpUtil.login(user.getId());

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", StpUtil.getTokenValue());
        result.put("user", user);
        user.setPassword(null); // 不返回密码

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerDoctor(DoctorRegisterDTO registerDTO) {
        // 1. 检查用户名是否存在
        long count = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, registerDTO.getUsername()));
        if (count > 0) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        // 2. 检查手机号是否存在
        if (StringUtils.hasText(registerDTO.getPhone())) {
            count = this.count(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, registerDTO.getPhone()));
            if (count > 0) {
                throw new BusinessException(ResultCode.PHONE_EXISTS);
            }
        }

        // 3. 创建用户账号
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(BCrypt.hashpw(registerDTO.getPassword()));
        user.setRealName(registerDTO.getName());
        user.setPhone(registerDTO.getPhone());
        user.setIdCard(registerDTO.getIdCard());
        user.setGender(registerDTO.getGender());
        user.setRole("DOCTOR");
        user.setStatus(1);

        // 4. 保存用户
        this.save(user);

        // 5. 关联医生角色（假设角色ID为3，需要根据实际情况调整）
        SysUserRole sysUserRole = new SysUserRole();
        sysUserRole.setUserId(user.getId());
        sysUserRole.setRoleId(3L);
        sysUserRoleMapper.insert(sysUserRole);

        // 6. 创建医生信息
        Doctor doctor = new Doctor();
        doctor.setUserId(user.getId());
        doctor.setDeptId(registerDTO.getDepartmentId());
        doctor.setName(registerDTO.getName());
        doctor.setEmployeeNo(registerDTO.getEmployeeNo());
        doctor.setTitle(registerDTO.getTitle());
        doctor.setSpecialty(registerDTO.getSpecialty());
        doctor.setIntroduction(registerDTO.getIntroduction());
        doctor.setRegFee(registerDTO.getRegFee() != null ? registerDTO.getRegFee() : new BigDecimal("50.00"));
        doctor.setStatus(1);
        doctor.setSort(0);
        doctor.setAppointmentCount(0);

        // 7. 保存医生信息
        doctorService.save(doctor);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO registerDTO) {
        // 1. 检查用户名是否存在
        long count = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, registerDTO.getUsername()));
        if (count > 0) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        // 2. 检查手机号是否存在
        if (StringUtils.hasText(registerDTO.getPhone())) {
            count = this.count(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, registerDTO.getPhone()));
            if (count > 0) {
                throw new BusinessException(ResultCode.PHONE_EXISTS);
            }
        }

        // 3. 准备用户数据
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(BCrypt.hashpw(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName());
        user.setPhone(registerDTO.getPhone());
        user.setIdCard(registerDTO.getIdCard());
        user.setGender(registerDTO.getGender());
        user.setRole("PATIENT");
        user.setStatus(1);

        // =========== 关键修改开始 ===========

        // 4. 先保存用户！(这一步执行后，MyBatisPlus 会自动把生成的 ID 回填到 user 对象中)
        this.save(user);

        // 5. 现在 user.getId() 才有值，可以关联角色了
        SysUserRole sysUserRole = new SysUserRole();
        sysUserRole.setUserId(user.getId()); // 获取刚才生成的 ID
        sysUserRole.setRoleId(4L); // 假设 4L 是患者角色 ID
        sysUserRoleMapper.insert(sysUserRole);

        // =========== 关键修改结束 ===========
    }

    @Override
    public User getCurrentUser() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = this.getById(userId);
        List<SysRole> role = sysRoleMapper.selectRolesByUserId(userId);
        user.setRole(role.get(0).getRoleCode());

        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setPassword(null);
        return user;
    }

    @Override
    public IPage<User> getSysUserPage(Page<User> page, String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        // 1. 用户名查询条件
        if (StringUtils.hasText(username)) {
            wrapper.like(User::getUsername, username);
        }

        // 2. 核心业务逻辑：排除患者
        // 把复杂的 SQL 逻辑隐藏在这里，Controller 不需要知道细节
        // 注意：确保你的数据库表名没有写错
        String filterSql = "id NOT IN (SELECT user_id FROM sys_user_role sur " +
                "LEFT JOIN sys_role sr ON sur.role_id = sr.id " +
                "WHERE sr.role_code = 'PATIENT')";
        wrapper.apply(filterSql);

        // 3. 排序
        wrapper.orderByDesc(User::getCreateTime);

        // 4. 执行查询
        Page<User> result = this.page(page, wrapper);

        // 5. 数据脱敏（把密码设为空）
        if (result.getRecords() != null) {
            result.getRecords().forEach(u -> u.setPassword(null));
        }

        return result;
    }

    @Override
    public void updatePassword(String oldPassword, String newPassword) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = this.getById(userId);

//        String encryptOldPassword = DigestUtil.md5Hex(oldPassword);
//        if (!encryptOldPassword.equals(user.getPassword())) {
//            throw new BusinessException("原密码错误");
//        }
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }

        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setPassword(BCrypt.hashpw(newPassword));
        this.updateById(updateUser);
    }
}