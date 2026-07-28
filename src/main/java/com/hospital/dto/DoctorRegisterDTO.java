package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "医生注册请求")
public class DoctorRegisterDTO {

    @Schema(description = "用户名", required = true)
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "密码", required = true)
    @NotBlank(message = "密码不能为空")
    private String password;

    @Schema(description = "医生姓名", required = true)
    @NotBlank(message = "姓名不能为空")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "性别：1-男，2-女")
    private Integer gender;

    @Schema(description = "所属科室ID", required = true)
    @NotNull(message = "科室不能为空")
    private Long departmentId;

    @Schema(description = "职称")
    private String title;

    @Schema(description = "专长")
    private String specialty;

    @Schema(description = "简介")
    private String introduction;

    @Schema(description = "挂号费")
    private BigDecimal regFee;

    @Schema(description = "工号")
    private String employeeNo;
}

