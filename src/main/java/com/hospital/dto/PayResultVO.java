package com.hospital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "支付结果")
public class PayResultVO {

    @Schema(description = "支付单号")
    private String paymentNo;

    @Schema(description = "支付方式")
    private String payType;

    @Schema(description = "支付二维码链接（微信Native支付）")
    private String codeUrl;

    @Schema(description = "支付表单（支付宝网页支付）")
    private String payForm;

    @Schema(description = "支付链接")
    private String payUrl;
}