package com.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hospital.common.annotation.OperationLog;
import com.hospital.common.result.Result;
import com.hospital.dto.DoctorProfileDTO;
import com.hospital.dto.MedicalRecordDTO;
import com.hospital.dto.MedicalRecordUpdateDTO;
import com.hospital.entity.*;
import com.hospital.service.AvatarService;
import com.hospital.service.DoctorService;
import com.hospital.service.MedicalRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/doctor")
@RequiredArgsConstructor
@SaCheckRole("DOCTOR")
@Tag(name = "医生端接口", description = "医生专属功能")
public class DoctorPortalController {

    private final DoctorService doctorService;

    private final MedicalRecordService medicalRecordService;

    private final AvatarService avatarService;

    // ==================== 个人中心 ====================

    @GetMapping("/profile")
    @Operation(summary = "获取个人信息")
    public Result<Doctor> getProfile() {
        Long userId = StpUtil.getLoginIdAsLong();
        Doctor doctor = doctorService.getByUserId(userId);
        return Result.success(doctor);
    }

    @PutMapping("/profile")
    @Operation(summary = "修改个人信息")
    @OperationLog(module = "医生端", operation = "修改个人信息")
    public Result<Void> updateProfile(@Valid @RequestBody DoctorProfileDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        doctorService.updateProfile(userId, dto);
        return Result.success();
    }

    @PostMapping("/avatar")
    @Operation(summary = "上传头像")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = StpUtil.getLoginIdAsLong();
        Doctor doctor = doctorService.getByUserId(userId);

        if (doctor == null) {
            return Result.error("医生信息不存在");
        }

        // 上传新头像
        String newAvatarUrl = avatarService.uploadAvatar(file);

        // 更新医生头像
        Doctor update = new Doctor();
        update.setId(doctor.getId());
        update.setPhoto(newAvatarUrl);
        doctorService.updateById(update);

        // 删除旧头像
        avatarService.deleteAvatar(doctor.getPhoto());

        return Result.success(newAvatarUrl);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取统计数据")
    public Result<Map<String, Object>> getStatistics() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(doctorService.getMyStatistics(userId));
    }

    // ==================== 排班管理 ====================

    @GetMapping("/schedule")
    @Operation(summary = "我的排班")
    public Result<List<Schedule>> getMySchedules(
            @Parameter(description = "开始日期")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(doctorService.getMySchedules(userId, startDate, endDate));
    }

    // ==================== 预约管理 ====================

    @GetMapping("/appointment")
    @Operation(summary = "我的预约列表") // 对应前端 getAppointmentList 调用的接口
    public Result<IPage<Appointment>> getMyAppointments(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            // ✅ 新增：接收患者姓名参数
            @Parameter(description = "患者姓名") @RequestParam(required = false) String patientName) {

        Long userId = StpUtil.getLoginIdAsLong();
        // 将 patientName 传给 Service
        return Result.success(doctorService.getMyAppointments(userId, pageNum, pageSize, date, status, patientName));
    }

    @GetMapping("/appointment/today")
    @Operation(summary = "今日预约")
    public Result<IPage<Appointment>> getTodayAppointments(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
    @Parameter(description = "患者姓名") @RequestParam(required = false) String patientName) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(doctorService.getMyAppointments(userId, pageNum, pageSize, LocalDate.now(), null,patientName));
    }

    @PutMapping("/appointment/{id}/complete")
    @Operation(summary = "完成就诊")
    @OperationLog(module = "医生端", operation = "完成就诊")
    public Result<Void> completeAppointment(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        doctorService.completeAppointment(userId, id);
        return Result.success();
    }

    // ==================== 评价管理 ====================

    @GetMapping("/evaluation")
    @Operation(summary = "我的评价列表")
    public Result<IPage<Evaluation>> getMyEvaluations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(doctorService.getMyEvaluations(userId, pageNum, pageSize));
    }

    @PutMapping("/evaluation/{id}/reply")
    @Operation(summary = "回复评价")
    @OperationLog(module = "医生端", operation = "回复评价")
    public Result<Void> replyEvaluation(
            @PathVariable Long id,
            @RequestParam String reply) {
        Long userId = StpUtil.getLoginIdAsLong();
        doctorService.replyEvaluation(userId, id, reply);
        return Result.success();
    }

    // ==================== 病历管理 ====================

    @GetMapping("/medical-record")
    @Operation(summary = "我填写的病历列表")
    public Result<IPage<MedicalRecord>> myMedicalRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String patientName) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(medicalRecordService.pageDoctorRecords(userId, pageNum, pageSize, patientName));
    }

    @GetMapping("/medical-record/{id}")
    @Operation(summary = "病历详情")
    public Result<MedicalRecord> getMedicalRecord(@PathVariable Long id) {
        return Result.success(medicalRecordService.getRecordDetail(id));
    }

    @GetMapping("/medical-record/appointment/{appointmentId}")
    @Operation(summary = "根据预约查询病历")
    public Result<MedicalRecord> getRecordByAppointment(@PathVariable Long appointmentId) {
        return Result.success(medicalRecordService.getByAppointmentId(appointmentId));
    }

    @PostMapping("/medical-record")
    @Operation(summary = "创建病历")
    @OperationLog(module = "医生端", operation = "创建病历")
    public Result<MedicalRecord> createMedicalRecord(@Valid @RequestBody MedicalRecordDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(medicalRecordService.createRecord(userId, dto));
    }

    @PutMapping("/medical-record")
    @Operation(summary = "更新病历")
    @OperationLog(module = "医生端", operation = "更新病历")
    public Result<Void> updateMedicalRecord(@Valid @RequestBody MedicalRecordUpdateDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        medicalRecordService.updateRecord(userId, dto);
        return Result.success();
    }
}