package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Schema(description = "排班请求")
public class ScheduleDTO {

    @Schema(description = "医生ID", required = true)
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;

    @Schema(description = "排班日期", required = true)
    @NotNull(message = "排班日期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate scheduleDate;

    @Schema(description = "时段：1-上午，2-下午", required = true)
    @NotNull(message = "时段不能为空")
    private Integer timePeriod;

    @Schema(description = "可预约总数")
    @Min(value = 1, message = "可预约数量至少为1")
    private Integer totalNum = 30;
}