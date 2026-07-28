package com.hospital.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hospital.common.exception.BusinessException;
import com.hospital.common.result.Result;
import com.hospital.dto.AppointmentDTO;
import com.hospital.entity.Appointment;
import com.hospital.entity.PatientMember;
import com.hospital.mapper.PatientMemberMapper;
import com.hospital.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/appointment")
@RequiredArgsConstructor
@Tag(name = "预约管理", description = "预约相关接口")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PatientMemberMapper patientMemberMapper;

    @PostMapping
    @Operation(summary = "创建预约")
    public Result<Appointment> create(@Valid @RequestBody AppointmentDTO appointmentDTO) {
        // 1. 获取当前登录用户 ID
        Long userId = StpUtil.getLoginIdAsLong();

        // 2. 安全校验与数据填充核心逻辑
        if (appointmentDTO.getPatientId() != null) {
            // 查询数据库中的就诊人信息
            PatientMember member = patientMemberMapper.selectById(appointmentDTO.getPatientId());

            // ⛔ 安全拦截：防止横向越权（IDOR）
            // 必须校验：(就诊人存在) 且 (就诊人的所属用户 == 当前登录用户)
            if (member == null || !member.getUserId().equals(userId)) {
                throw new BusinessException("非法操作：就诊人不存在或不属于您");
            }

            // 🔒 数据清洗：强制使用数据库里的真实信息覆盖前端传来的数据
            // 确保落库的姓名/电话/身份证是真实的
            appointmentDTO.setPatientName(member.getName());
            appointmentDTO.setPatientPhone(member.getPhone());
            appointmentDTO.setPatientIdCard(member.getIdCard());
        } else {
            // 强制要求选择就诊人
            throw new BusinessException("请选择就诊人");
        }

        // 3. 调用 Service
        return Result.success(appointmentService.createAppointment(appointmentDTO));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消预约")
    public Result<Void> cancel(@PathVariable Long id) {
        // Service 层已经做了详细的“就诊人归属权”校验
        appointmentService.cancelAppointment(id);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除预约订单")
    public Result<Void> delete(@PathVariable Long id) {
        Long currentUserId = StpUtil.getLoginIdAsLong();
        Appointment app = appointmentService.getById(id);

        if (app == null) {
            return Result.success();
        }

        // ⚠️【核心修复】权限校验逻辑修正
        // 错误写法：if (!app.getPatientId().equals(currentUserId))
        // 原因：app.getPatientId() 是孩子的ID，currentUserId 是家长的ID，两者不相等是正常的。

        // ✅ 正确写法：查出就诊人，判断就诊人是否属于当前用户
        PatientMember member = patientMemberMapper.selectById(app.getPatientId());

        // 如果就诊人不存在，或者就诊人的 userId 不等于当前登录 ID，则无权删除
        if (member == null || !member.getUserId().equals(currentUserId)) {
            throw new BusinessException("无权删除该订单");
        }

        // 执行删除（逻辑删除）
        appointmentService.removeById(id);
        return Result.success();
    }

    @GetMapping("/my")
    @Operation(summary = "我的预约列表")
    public Result<IPage<Appointment>> myAppointments(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        // Service 层已经修改为“查询该账号下所有就诊人的预约”，直接调用即可
        return Result.success(appointmentService.pageUserAppointment(pageNum, pageSize, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "预约详情")
    public Result<Appointment> getById(@PathVariable Long id) {
        // 建议在 Service 的 getAppointmentDetail 里也加上类似 delete 的权限校验
        return Result.success(appointmentService.getAppointmentDetail(id));
    }
}