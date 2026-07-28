package com.hospital.controller;

import cn.dev33.satoken.secure.BCrypt;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.annotation.OperationLog;
import com.hospital.common.exception.BusinessException;
import com.hospital.common.result.Result;
import com.hospital.dto.ComplaintHandleDTO;
import com.hospital.dto.DoctorCreateDTO;
import com.hospital.dto.ScheduleDTO;
import com.hospital.entity.*;
import com.hospital.service.*;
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

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "管理员接口", description = "需要管理员权限")
public class AdminController {

    private final DepartmentService departmentService;
    private final DoctorService doctorService;
    private final ScheduleService scheduleService;
    private final AppointmentService appointmentService;
    private final UserService userService;
    private final ComplaintService complaintService;
    private final EvaluationService evaluationService;
    private final SysRoleService sysRoleService;
    private final MedicalRecordService medicalRecordService;
    private final AvatarService avatarService;

    // ========== 科室管理 ==========

    @PostMapping("/department")
    @Operation(summary = "新增科室")
    public Result<Void> addDepartment(@RequestBody Department department) {
        departmentService.save(department);
        return Result.success();
    }

    @PutMapping("/department")
    @Operation(summary = "修改科室")
    public Result<Void> updateDepartment(@RequestBody Department department) {
        departmentService.updateById(department);
        return Result.success();
    }

    @DeleteMapping("/department/{id}")
    @Operation(summary = "删除科室")
    public Result<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.removeById(id);
        return Result.success();
    }

    // ========== 医生管理 ==========

    @PostMapping("/doctor")
    @Operation(summary = "新增医生")
    public Result<Doctor> addDoctor(@RequestBody Doctor doctor) {

        // 1. 创建用户账号
        User user = new User();
        user.setUsername(doctor.getEmployeeNo());
        user.setRealName(doctor.getName());
        user.setPassword(BCrypt.hashpw("123456"));
        user.setRole("DOCTOR");
        user.setStatus(1);
        userService.save(user);

        doctor.setUserId(user.getId());

        doctorService.save(doctor);

        sysRoleService.assignUserRoles(user.getId(), List.of(3L));


        return Result.success(doctor);
    }

    @PutMapping("/doctor")
    @Operation(summary = "修改医生")
    public Result<Void> updateDoctor(@RequestBody Doctor doctor) {
        doctorService.updateById(doctor);
        return Result.success();
    }

    @DeleteMapping("/appointment/{id}") // 假设类的 @RequestMapping 是 /admin
    @Operation(summary = "删除预约订单（管理员）")
    public Result<Void> deleteAppointment(@PathVariable Long id) {
        // 1. 查询预约是否存在 (为了严谨，也可以直接调用 removeById)
        Appointment app = appointmentService.getById(id);

        // 如果数据本身就不存在，直接返回成功（保持接口幂等性）
        if (app == null) {
            return Result.success();
        }

        // 2. 核心区别：管理员不需要校验 PatientMember 归属
        // 管理员是系统维护者，可以直接删除任何人的预约

        // 3. 执行删除
        boolean success = appointmentService.removeById(id);

        if (success) {
            return Result.success();
        } else {
            return Result.error("删除失败");
        }
    }

    @DeleteMapping("/doctor/{id}")
    @Operation(summary = "删除医生")
    public Result<Void> deleteDoctor(@PathVariable Long id) {
        doctorService.removeById(id);
        return Result.success();
    }

    @PostMapping("/doctor/create")
    @Operation(summary = "创建医生（含账号）")
    public Result<Void> createDoctor(@RequestBody DoctorCreateDTO dto) {
        // 1. 创建用户账号
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setRealName(dto.getName());
        user.setPhone(dto.getPhone());
        user.setRole("DOCTOR");
        user.setStatus(1);
        userService.save(user);

        // 2. 创建医生信息
        Doctor doctor = new Doctor();
        doctor.setUserId(user.getId());
        doctor.setDeptId(dto.getDepartmentId());
        doctor.setName(dto.getName());
        doctor.setTitle(dto.getTitle());
        doctor.setSpecialty(dto.getSpecialty());
        doctor.setIntroduction(dto.getIntroduction());
        doctor.setRegFee(dto.getConsultationFee());
        doctor.setStatus(1);
        doctorService.save(doctor);

        // 3. 分配医生角色
        sysRoleService.assignUserRoles(user.getId(), List.of(3L)); // 假设医生角色ID是3

        return Result.success();
    }

    @PostMapping("/doctor/avatar")
    @Operation(summary = "上传头像")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file, @RequestParam Long userId) {

        // 1. 先查旧头像（更新前）
        User dbUser = userService.getById(userId);
        String oldAvatar = dbUser != null ? dbUser.getAvatar() : null;

        // 2. 上传新头像
        String newAvatarUrl = avatarService.uploadAvatar(file);

        // 3. 更新用户头像
        User update = new User();
        update.setId(userId);
        update.setAvatar(newAvatarUrl);
        userService.updateById(update);

        // 4. 删除旧头像（注意：不要删新头像）
        if (oldAvatar != null && !oldAvatar.isBlank() && !oldAvatar.equals(newAvatarUrl)) {
            avatarService.deleteAvatar(oldAvatar);
        }

        return Result.success(newAvatarUrl);
    }

    // ========== 排班管理 ==========

    @PostMapping("/schedule")
    @Operation(summary = "新增排班")
    public Result<Void> addSchedule(@Valid @RequestBody ScheduleDTO scheduleDTO) {
        scheduleService.createSchedule(scheduleDTO);
        return Result.success();
    }

    @PostMapping("/schedule/batch")
    @Operation(summary = "批量创建排班（一周）")
    public Result<Void> batchCreateSchedule(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(defaultValue = "30") Integer totalNum) {
        scheduleService.batchCreateSchedule(doctorId, startDate, totalNum);
        return Result.success();
    }

    @PutMapping("/schedule/{id}/status")
    @Operation(summary = "更新排班状态")
    public Result<Void> updateScheduleStatus(@PathVariable Long id, @RequestParam Integer status) {
        Schedule schedule = new Schedule();
        schedule.setId(id);
        schedule.setStatus(status);
        scheduleService.updateById(schedule);
        return Result.success();
    }

    @DeleteMapping("/schedule/{id}")
    @Operation(summary = "删除排班")
    public Result<Void> deleteSchedule(@PathVariable Long id) {
        // 1. 先检查是否有相关的预约记录
        long count = appointmentService.count(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getScheduleId, id)); // 假设 Appointment 实体有 getScheduleId 方法

        if (count > 0) {
            // 如果有预约，抛出业务异常，告诉前端无法删除
            throw new BusinessException("该排班已有 " + count + " 个预约记录，无法删除！请先取消预约。");
        }

        // 2. 如果没有预约，才执行物理删除
        scheduleService.removeById(id);
        return Result.success();
    }

    // ========== 预约管理 ==========

    @GetMapping("/appointment")
    @Operation(summary = "预约列表（管理员）")
    public Result<IPage<Appointment>> listAppointments(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {

        // 1. 构造分页和查询条件 (保持不变)
        Page<Appointment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Appointment::getStatus, status);
        }
        wrapper.orderByDesc(Appointment::getCreateTime);

        // 2. 执行基础查询 (此时 doctorName 和 departmentName 为空)
        IPage<Appointment> resultPage = appointmentService.page(page, wrapper);

        // 3. 【核心修改】遍历列表，手动填充非数据库字段
        if (resultPage.getRecords() != null && !resultPage.getRecords().isEmpty()) {
            resultPage.getRecords().forEach(item -> {
                // 填充医生姓名
                if (item.getDoctorId() != null) {
                    // 假设你的 Doctor 实体类叫 Doctor，且有 getName() 方法
                    Doctor doctor = doctorService.getById(item.getDoctorId());
                    if (doctor != null) {
                        item.setDoctorName(doctor.getName()); // 或者是 getRealName()，取决于你医生实体的字段
                    }
                }

                // 填充科室名称
                if (item.getDeptId() != null) {
                    // 假设你的 Department 实体类叫 Department，且有 getName() 方法
                    Department dept = departmentService.getById(item.getDeptId());
                    if (dept != null) {
                        item.setDepartmentName(dept.getName());
                    }
                }
            });
        }

        // 4. 返回处理后的结果
        return Result.success(resultPage);
    }

    @PutMapping("/appointment/{id}/complete")
    @Operation(summary = "完成就诊")
    public Result<Void> completeAppointment(@PathVariable Long id) {
        appointmentService.completeAppointment(id);
        return Result.success();
    }

    // ========== 用户管理 ==========

    @GetMapping("/user")
    @Operation(summary = "用户列表")
    public Result<IPage<User>> listUsers(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        IPage<User> result = userService.page(page);
        // 隐藏密码
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(result);
    }

    @PutMapping("/user/{id}/status")
    @Operation(summary = "更新用户状态")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        userService.updateById(user);
        return Result.success();
    }


    // ========== 评价管理 ==========

    @GetMapping("/evaluation/list")
    @Operation(summary = "评价列表（管理员）")
    public Result<IPage<Evaluation>> evaluationList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long deptId) {
        return Result.success(evaluationService.pageEvaluation(pageNum, pageSize, doctorId, deptId));
    }

    @PutMapping("/evaluation/{id}/reply")
    @Operation(summary = "回复评价")
    public Result<Void> replyEvaluation(@PathVariable Long id, @RequestParam String reply) {
        evaluationService.replyEvaluation(id, reply);
        return Result.success();
    }

    @PutMapping("/evaluation/{id}/hide")
    @Operation(summary = "隐藏评价")
    public Result<Void> hideEvaluation(@PathVariable Long id) {
        Evaluation evaluation = new Evaluation();
        evaluation.setId(id);
        evaluation.setStatus(0);
        evaluationService.updateById(evaluation);
        return Result.success();
    }

// ========== 投诉管理 ==========

    @GetMapping("/complaint/list")
    @Operation(summary = "投诉列表（管理员）")
    public Result<IPage<Complaint>> complaintList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "状态：0-待处理，1-处理中，2-已处理，3-已驳回")
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long doctorId) {
        return Result.success(complaintService.pageComplaint(pageNum, pageSize, status, doctorId));
    }

    @PutMapping("/complaint/handle")
    @Operation(summary = "处理投诉")
    public Result<Void> handleComplaint(@Valid @RequestBody ComplaintHandleDTO dto) {
        complaintService.handleComplaint(dto);
        return Result.success();
    }

    @PutMapping("/complaint/{id}/accept")
    @Operation(summary = "受理投诉")
    public Result<Void> acceptComplaint(@PathVariable Long id) {
        Complaint complaint = new Complaint();
        complaint.setId(id);
        complaint.setStatus(1);  // 处理中
        complaintService.updateById(complaint);
        return Result.success();
    }

    // ==================== 病历管理 ====================

    @GetMapping("/medical-record")
    @Operation(summary = "病历列表")
    public Result<IPage<MedicalRecord>> listMedicalRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long deptId) {
        return Result.success(medicalRecordService.pageRecords(pageNum, pageSize, patientName, doctorId, deptId));
    }

    @GetMapping("/medical-record/{id}")
    @Operation(summary = "病历详情")
    public Result<MedicalRecord> getMedicalRecordDetail(@PathVariable Long id) {
        return Result.success(medicalRecordService.getRecordDetail(id));
    }

    @DeleteMapping("/medical-record/{id}")
    @Operation(summary = "删除病历")
    @OperationLog(module = "病历管理", operation = "删除病历")
    public Result<Void> deleteMedicalRecord(@PathVariable Long id) {
        medicalRecordService.removeById(id);
        return Result.success();
    }
}