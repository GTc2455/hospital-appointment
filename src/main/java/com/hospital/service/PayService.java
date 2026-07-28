package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hospital.dto.PayRequestDTO;
import com.hospital.dto.PayResultVO;
import com.hospital.entity.PaymentOrder;
import com.hospital.entity.RefundOrder;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;

public interface PayService {

    /**
     * 创建支付订单
     */
    PayResultVO createPayment(PayRequestDTO request);

    /**
     * 查询支付状态
     */
    PaymentOrder queryPaymentStatus(String paymentNo);

    /**
     * 微信支付回调
     */
//    String wechatNotify(HttpServletRequest request);

    /**
     * 支付宝回调
     */
    String alipayNotify(HttpServletRequest request);

    /**
     * 申请退款
     * @param appointNo 预约单号
     * @param reason 退款原因
     */
    void refund(String appointNo, String reason);

    /**
     * 关闭支付订单
     */
    void closePayment(String paymentNo);


    /**
     * 分页查询支付订单
     * @param orderNo 支付单号或预约单号
     * @param patientName 支持按患者姓名模糊搜
     */
    IPage<PaymentOrder> getPaymentPage(Integer pageNum, Integer pageSize, String orderNo, Integer status, LocalDate startDate, LocalDate endDate, String patientName);

    /**
     * 获取支付详情（包含患者信息）
     */
    PaymentOrder getPaymentDetail(Long id);

    /**
     * 分页查询退款订单
     */
    IPage<RefundOrder> getRefundPage(Integer pageNum, Integer pageSize, String refundNo, Integer status, LocalDate startDate, LocalDate endDate);

    /**
     * 获取退款详情
     */
    RefundOrder getRefundDetail(Long id);
}