package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "支付请求")
public class PayRequestDTO {

    @Schema(description = "预约单号", required = true)
    @NotBlank(message = "预约单号不能为空")
    private String appointNo;  // 改为 appointNo

    @Schema(description = "支付方式：WECHAT-微信，ALIPAY-支付宝", required = true)
    @NotBlank(message = "支付方式不能为空")
    private String payType;
}