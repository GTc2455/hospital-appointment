package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "病历更新请求")
public class MedicalRecordUpdateDTO {

    @Schema(description = "病历ID", required = true)
    @NotNull(message = "病历ID不能为空")
    private Long id;

    @Schema(description = "主诉")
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
}