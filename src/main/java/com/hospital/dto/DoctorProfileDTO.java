package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "医生个人信息修改")
public class DoctorProfileDTO {

    @Schema(description = "专长")
    @Size(max = 200, message = "专长不能超过200字")
    private String specialty;

    @Schema(description = "简介")
    @Size(max = 1000, message = "简介不能超过1000字")
    private String introduction;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "挂号费")
    private BigDecimal consultationFee;
}