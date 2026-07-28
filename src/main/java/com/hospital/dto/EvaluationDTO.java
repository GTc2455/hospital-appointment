package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Schema(description = "评价请求")
public class EvaluationDTO {

    @Schema(description = "预约单号", required = true)
    @NotBlank(message = "预约单号不能为空")
    private String appointNo;

    @Schema(description = "评分：1-5星", required = true)
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低1星")
    @Max(value = 5, message = "评分最高5星")
    private Integer score;

    @Schema(description = "评价内容")
    @Size(max = 500, message = "评价内容不能超过500字")
    private String content;

    @Schema(description = "是否匿名：0-否，1-是")
    private Integer isAnonymous = 0;
}