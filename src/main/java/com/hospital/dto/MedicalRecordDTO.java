package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "病历请求")
public class MedicalRecordDTO {

    @Schema(description = "预约ID", required = true)
    @NotNull(message = "预约ID不能为空")
    private Long appointmentId;

    @Schema(description = "主诉", required = true)
    @NotBlank(message = "主诉不能为空")
    private String chiefComplaint;

    @Schema(description = "现病史")
    private String presentIllness;

    @Schema(description = "既往史")
    private String pastHistory;

    @Schema(description = "过敏史")
    private String allergyHistory;

    @Schema(description = "体格检查")
    private String physicalExam;

    @Schema(description = "诊断结果", required = true)
    @NotBlank(message = "诊断结果不能为空")
    private String diagnosis;

    @Schema(description = "治疗方案")
    private String treatmentPlan;

    @Schema(description = "处方")
    private String prescription;

    @Schema(description = "医嘱")
    private String advice;
}