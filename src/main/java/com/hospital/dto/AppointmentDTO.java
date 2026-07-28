package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "预约请求")
public class AppointmentDTO {

    @Schema(description = "排班ID", required = true)
    @NotNull(message = "排班ID不能为空")
    private Long scheduleId;

    @Schema(description = "排班时段ID", required = true)
    @NotNull(message = "排班时段ID不能为空")
    private Long scheduleItemId;

    // ✅ 新增：关联的就诊人ID (建议加上，方便后端校验归属关系)
    @Schema(description = "就诊人ID")
    private Long patientId;

    @Schema(description = "就诊人姓名", required = true)
    @NotBlank(message = "就诊人姓名不能为空")
    private String patientName;

    @Schema(description = "就诊人手机", required = true)
    @NotBlank(message = "就诊人手机不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String patientPhone;

    @Schema(description = "就诊人身份证")
    private String patientIdCard;

    @Schema(description = "备注")
    private String remark;
}