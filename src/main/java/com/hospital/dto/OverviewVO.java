package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "概览统计")
public class OverviewVO {

    @Schema(description = "今日预约数")
    private Integer todayAppointments;

    @Schema(description = "今日收入")
    private BigDecimal todayIncome;

    @Schema(description = "总用户数")
    private Integer totalUsers;

    @Schema(description = "总医生数")
    private Integer totalDoctors;

    @Schema(description = "总预约数")
    private Integer totalAppointments;

    @Schema(description = "待处理预约")
    private Integer pendingAppointments;

    @Schema(description = "待处理投诉")
    private Integer pendingComplaints;

    @Schema(description = "预约趋势（近7天）")
    private List<StatItemVO> appointmentTrend;

    @Schema(description = "收入趋势（近7天）")
    private List<StatItemVO> incomeTrend;
}