package com.hospital.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hospital.common.result.Result;
import com.hospital.entity.MedicalRecord;
import com.hospital.service.MedicalRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
@Tag(name = "患者端接口", description = "患者专属功能")
public class PatientController {

    private final MedicalRecordService medicalRecordService;

    @GetMapping("/medical-record")
    @Operation(summary = "我的病历列表", description = "查询当前用户及其就诊人的所有病历")
    public Result<IPage<MedicalRecord>> myMedicalRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = StpUtil.getLoginIdAsLong();
        // 使用新方法查询用户及其就诊人的病历
        return Result.success(medicalRecordService.pageUserAndMembersRecords(userId, pageNum, pageSize));
    }

    @GetMapping("/medical-record/{id}")
    @Operation(summary = "病历详情", description = "查看病历详情,支持查看本人及就诊人的病历")
    public Result<MedicalRecord> getMedicalRecord(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();

        // 验证是否有权限查看此病历(病历属于当前用户或其就诊人)
        if (!medicalRecordService.checkRecordAccessPermission(userId, id)) {
            return Result.error("无权查看此病历");
        }

        MedicalRecord record = medicalRecordService.getRecordDetail(id);
        return Result.success(record);
    }

    @GetMapping("/medical-record/appointment/{appointmentId}")
    @Operation(summary = "根据预约查询病历")
    public Result<MedicalRecord> getByAppointment(@PathVariable Long appointmentId) {
        return Result.success(medicalRecordService.getByAppointmentId(appointmentId));
    }
}