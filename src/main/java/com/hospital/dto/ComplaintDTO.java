package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "投诉请求")
public class ComplaintDTO {

    @Schema(description = "被投诉医生ID", required = true)
    @NotNull(message = "请选择要投诉的医生")
    private Long doctorId;

    @Schema(description = "投诉理由", required = true)
    @NotBlank(message = "投诉理由不能为空")
    @Size(min = 10, max = 1000, message = "投诉理由需要10-1000字")
    private String reason;

    @Schema(description = "联系电话（可选，方便回访）")
    private String contactPhone;

    @Schema(description = "是否匿名：0-否，1-是")
    private Integer isAnonymous = 0;
}