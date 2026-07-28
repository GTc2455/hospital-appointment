package com.hospital.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hospital.common.result.Result;
import com.hospital.entity.Doctor;
import com.hospital.entity.UserFollow;
import com.hospital.service.DoctorService;
import com.hospital.service.UserFollowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "关注管理")
@RestController
@RequestMapping("/follow")
public class FollowController {

    @Autowired
    private UserFollowService followService;

    @Autowired
    private DoctorService doctorService;

    @Operation(summary = "关注/取消关注医生")
    @PostMapping("/doctor/{doctorId}")
    public Result<String> follow(@PathVariable Long doctorId) {
        Long userId = StpUtil.getLoginIdAsLong();

        UserFollow exist = followService.getOne(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getUserId, userId)
                .eq(UserFollow::getDoctorId, doctorId));

        if (exist != null) {
            followService.removeById(exist.getId());
            return Result.success("已取消关注");
        } else {
            UserFollow follow = new UserFollow();
            follow.setUserId(userId);
            follow.setDoctorId(doctorId);
            followService.save(follow);
            return Result.success("关注成功");
        }
    }

    @Operation(summary = "检查是否已关注")
    @GetMapping("/check/{doctorId}")
    public Result<Boolean> checkFollow(@PathVariable Long doctorId) {
        if (!StpUtil.isLogin()) {
            return Result.success(false);
        }
        Long userId = StpUtil.getLoginIdAsLong();
        long count = followService.count(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getUserId, userId)
                .eq(UserFollow::getDoctorId, doctorId));
        return Result.success(count > 0);
    }

    @Operation(summary = "获取我的关注列表")
    @GetMapping("/my")
    public Result<List<Doctor>> myFollows() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<UserFollow> follows = followService.list(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getUserId, userId));

        if (follows.isEmpty()) {
            return Result.success(Collections.emptyList());
        }

        List<Long> doctorIds = follows.stream()
                .map(UserFollow::getDoctorId)
                .collect(Collectors.toList());

        List<Doctor> doctors = doctorService.listByIds(doctorIds);
        return Result.success(doctors);
    }
}