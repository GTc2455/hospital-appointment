package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("medical_record")
@Schema(description = "就诊病历")
public class MedicalRecord {

    @TableId(type = IdType.AUTO)
    @Schema(description = "病历ID")
    private Long id;

    @Schema(description = "病历号")
    private String recordNo;

    @Schema(description = "预约ID")
    private Long appointmentId;

    @Schema(description = "患者ID")
    private Long patientId;

    @Schema(description = "医生ID")
    private Long doctorId;

    @Schema(description = "科室ID")
    private Long deptId;

    @Schema(description = "就诊日期")
    private LocalDate visitDate;

    @Schema(description = "主诉（患者描述的主要症状）")
    private String chiefComplaint;

    @Schema(description = "现病史")
    private String presentIllness;

    @Schema(description = "既往史")
    private String pastHistory;

    @Schema(description = "过敏史")
    private String allergyHistory;

    @Schema(description = "体格检查")
    private String physicalExam;

    @Schema(description = "诊断结果")
    private String diagnosis;

    @Schema(description = "治疗方案")
    private String treatmentPlan;

    @Schema(description = "处方")
    private String prescription;

    @Schema(description = "医嘱")
    private String advice;

    @TableLogic
    @Schema(description = "逻辑删除")
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // ========== 非数据库字段 ==========

    @TableField(exist = false)
    @Schema(description = "患者姓名")
    private String patientName;

    @TableField(exist = false)
    @Schema(description = "患者手机")
    private String patientPhone;

    @TableField(exist = false)
    @Schema(description = "性别")
    private Integer gender;

    @TableField(exist = false)
    @Schema(description = "年龄")
    private Integer age;

    @TableField(exist = false)
    @Schema(description = "患者身份证")
    private String patientIdCard;

    @TableField(exist = false)
    @Schema(description = "医生姓名")
    private String doctorName;

    @TableField(exist = false)
    @Schema(description = "科室名称")
    private String deptName;

    @TableField(exist = false)
    @Schema(description = "预约单号")
    private String appointNo;
}