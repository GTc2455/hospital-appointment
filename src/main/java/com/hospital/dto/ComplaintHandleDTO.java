package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "投诉处理请求")
public class ComplaintHandleDTO {

    @Schema(description = "投诉ID", required = true)
    @NotNull(message = "投诉ID不能为空")
    private Long id;

    @Schema(description = "处理状态：2-已处理，3-已驳回", required = true)
    @NotNull(message = "处理状态不能为空")
    private Integer status;

    @Schema(description = "处理结果", required = true)
    @NotBlank(message = "处理结果不能为空")
    private String handleResult;
}