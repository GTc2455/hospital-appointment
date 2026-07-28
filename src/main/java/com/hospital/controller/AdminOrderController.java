package com.hospital.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;

import com.hospital.common.result.Result;
import com.hospital.entity.PaymentOrder;
import com.hospital.entity.RefundOrder;

import com.hospital.service.PayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/admin/order")
@Tag(name = "管理员-订单管理")
public class AdminOrderController {

    @Autowired
    private PayService orderService;

    // ==================== 支付订单管理 ====================

    @GetMapping("/payment/page")
    @Operation(summary = "支付订单列表")
    public Result<IPage<PaymentOrder>> listPaymentOrders(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "支付单号/预约单号") @RequestParam(required = false) String orderNo,
            @Parameter(description = "状态：0-待支付，1-已支付，2-已退款") @RequestParam(required = false) Integer status,
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @Parameter(description = "患者姓名") @RequestParam(required = false) String patientName
    ) {
        return Result.success(orderService.getPaymentPage(pageNum, pageSize, orderNo, status, startDate, endDate, patientName));
    }

    @GetMapping("/payment/{id}")
    @Operation(summary = "支付订单详情")
    public Result<PaymentOrder> getPaymentDetail(@PathVariable Long id) {
        return Result.success(orderService.getPaymentDetail(id));
    }

    // ==================== 退款订单管理 ====================

    @GetMapping("/refund/page")
    @Operation(summary = "退款订单列表")
    public Result<IPage<RefundOrder>> listRefundOrders(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "退款单号/原支付单号") @RequestParam(required = false) String refundNo,
            @Parameter(description = "状态：0-退款中，1-成功，2-失败") @RequestParam(required = false) Integer status,
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate
    ) {
        return Result.success(orderService.getRefundPage(pageNum, pageSize, refundNo, status, startDate, endDate));
    }

    @GetMapping("/refund/{id}")
    @Operation(summary = "退款订单详情")
    public Result<RefundOrder> getRefundDetail(@PathVariable Long id) {
        return Result.success(orderService.getRefundDetail(id));
    }
}