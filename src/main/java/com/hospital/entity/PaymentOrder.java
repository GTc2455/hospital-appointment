package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payment_order")
@Schema(description = "支付订单")
public class PaymentOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "支付单号")
    private String paymentNo;

    @Schema(description = "预约单号")
    private String appointNo;  // 改为 appointNo

    @Schema(description = "患者ID")
    private Long patientId;    // 改为 patientId

    @Schema(description = "支付金额")
    private BigDecimal amount;

    @Schema(description = "支付方式：WECHAT-微信，ALIPAY-支付宝")
    private String payType;

    @Schema(description = "第三方交易号")
    private String tradeNo;

    @Schema(description = "状态：0-待支付，1-已支付，2-已退款，3-已关闭")
    private Integer status;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "过期时间")
    private LocalDateTime expireTime;

    @Schema(description = "退款金额")
    private BigDecimal refundAmount;

    @Schema(description = "退款时间")
    private LocalDateTime refundTime;

    @Schema(description = "回调数据")
    private String notifyData;

    @Schema(description = "患者姓名")
    @TableField(exist = false)
    private String patientName;

    @Schema(description = "患者手机号")
    @TableField(exist = false)
    private String patientPhone;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}