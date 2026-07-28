package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("refund_order")
@Schema(description = "退款订单")
public class RefundOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "退款单号")
    private String refundNo;

    @Schema(description = "原支付单号")
    private String paymentNo;

    @Schema(description = "预约单号")
    private String appointNo;  // 改为 appointNo

    @Schema(description = "患者ID")
    private Long patientId;    // 改为 patientId

    @Schema(description = "退款金额")
    private BigDecimal refundAmount;

    @Schema(description = "退款原因")
    private String reason;

    @Schema(description = "第三方退款单号")
    private String tradeRefundNo;

    @Schema(description = "状态：0-退款中，1-退款成功，2-退款失败")
    private Integer status;

    @Schema(description = "退款成功时间")
    private LocalDateTime refundTime;

    @Schema(description = "患者姓名")
    @TableField(exist = false)
    private String patientName;

    @Schema(description = "患者手机号")
    @TableField(exist = false)
    private String patientPhone;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}