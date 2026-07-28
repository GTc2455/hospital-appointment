package com.hospital.dto;

import com.hospital.entity.PaymentOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "支付订单展示对象")
public class PaymentOrderVO extends PaymentOrder {

    @Schema(description = "患者姓名")
    private String patientName;

    // 如果需要，还可以加这几个方便前端展示
    @Schema(description = "科室名称")
    private String deptName;

    @Schema(description = "医生姓名")
    private String doctorName;
}