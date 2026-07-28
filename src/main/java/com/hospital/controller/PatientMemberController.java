package com.hospital.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.hospital.common.result.Result;
import com.hospital.entity.PatientMember;
import com.hospital.service.PatientMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "就诊人管理")
@RestController
@RequestMapping("/patient/member")
public class PatientMemberController {

    @Autowired
    private PatientMemberService memberService;

    @Operation(summary = "获取我的就诊人列表")
    @GetMapping("/list")
    public Result<List<PatientMember>> list() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(memberService.getMyMembers(userId));
    }

    @Operation(summary = "添加就诊人")
    @PostMapping
    public Result<Void> add(@RequestBody PatientMember member) {
        Long userId = StpUtil.getLoginIdAsLong();
        memberService.addMember(userId, member);
        return Result.success();
    }

    @Operation(summary = "修改就诊人")
    @PutMapping
    public Result<Void> update(@RequestBody PatientMember member) {
        // 简单校验权限，防止修改别人的数据
        PatientMember exist = memberService.getById(member.getId());
        if (exist == null || !exist.getUserId().equals(StpUtil.getLoginIdAsLong())) {
            return Result.error("无权操作");
        }
        memberService.updateById(member);
        return Result.success();
    }

    @Operation(summary = "删除就诊人")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        PatientMember exist = memberService.getById(id);
        if (exist != null && exist.getUserId().equals(StpUtil.getLoginIdAsLong())) {
            memberService.removeById(id);
        }
        return Result.success();
    }

    @Operation(summary = "就诊人详情")
    @GetMapping("/{id}")
    public Result<PatientMember> detail(@PathVariable Long id) {
        return Result.success(memberService.getById(id));
    }
}