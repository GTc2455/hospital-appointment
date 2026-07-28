package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "统计数据项")
public class StatItemVO {

    @Schema(description = "名称/日期")
    private String name;

    @Schema(description = "数量")
    private Integer count;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "评分")
    private BigDecimal score;
}