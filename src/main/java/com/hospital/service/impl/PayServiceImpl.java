package com.hospital.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradeRefundModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.exception.BusinessException;
import com.hospital.config.PayProperties;
import com.hospital.dto.PayRequestDTO;
import com.hospital.dto.PayResultVO;
import com.hospital.entity.Appointment;
import com.hospital.entity.PatientMember;
import com.hospital.entity.PaymentOrder;
import com.hospital.entity.RefundOrder;
import com.hospital.mapper.PatientMemberMapper;
import com.hospital.mapper.PaymentOrderMapper;
import com.hospital.mapper.RefundOrderMapper;
import com.hospital.service.AppointmentService;
import com.hospital.service.PatientMemberService;
import com.hospital.service.PayService;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.payments.nativepay.NativePayService;
import com.wechat.pay.java.service.payments.nativepay.model.Amount;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayRequest;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayResponse;
import com.wechat.pay.java.service.refund.RefundService;
import com.wechat.pay.java.service.refund.model.AmountReq;
import com.wechat.pay.java.service.refund.model.CreateRequest;
import com.wechat.pay.java.service.refund.model.Refund;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.BufferedReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayServiceImpl implements PayService {

    private final PaymentOrderMapper paymentOrderMapper;
    private final RefundOrderMapper refundOrderMapper;
    private final AppointmentService appointmentService;
    private final PayProperties payProperties;
    private final PatientMemberMapper patientMemberMapper;
    private final PatientMemberService patientMemberService;

    // 微信支付相关（可能为null）
//    private final NativePayService nativePayService;
//    private final RefundService refundService;
//    private final NotificationParser notificationParser;

    // 支付宝（可能为null）
    private final AlipayClient alipayClient;

    @Override
    @Transactional
    public PayResultVO createPayment(PayRequestDTO request) {
        Long loginUserId = StpUtil.getLoginIdAsLong();

        // 1. 查询预约订单 (只按订单号查，防止因 patientId 归属问题查不到)
        Appointment appointment = appointmentService.getOne(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getAppointNo, request.getAppointNo()));

        if (appointment == null) {
            throw new BusinessException("预约订单不存在");
        }

        // 2. 权限校验：检查这个预约单的就诊人，是否属于当前登录用户
        PatientMember member = patientMemberMapper.selectById(appointment.getPatientId());
        if (member == null || !member.getUserId().equals(loginUserId)) {
            throw new BusinessException("无权支付他人的订单");
        }

        if (appointment.getStatus() != 0) {
            throw new BusinessException("订单状态不正确");
        }

        // 3. 检查是否已有待支付订单
        PaymentOrder existOrder = paymentOrderMapper.selectOne(new LambdaQueryWrapper<PaymentOrder>()
                .eq(PaymentOrder::getAppointNo, request.getAppointNo())
                .eq(PaymentOrder::getStatus, 0)
                .gt(PaymentOrder::getExpireTime, LocalDateTime.now()));

        if (existOrder != null) {
            return buildPayResult(existOrder, appointment);
        }

        // 4. 创建支付订单
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPaymentNo(generatePaymentNo());
        paymentOrder.setAppointNo(request.getAppointNo());

        // ✅ 修正点：这里必须用 appointment.getPatientId()，不能用未定义的 patientId
        paymentOrder.setPatientId(appointment.getPatientId());

        paymentOrder.setAmount(appointment.getFee());
        paymentOrder.setPayType(request.getPayType());
        paymentOrder.setStatus(0);
        paymentOrder.setExpireTime(LocalDateTime.now().plusMinutes(30));
        paymentOrder.setCreateTime(LocalDateTime.now());

        // 5. 根据支付方式生成支付参数
        PayResultVO result = new PayResultVO();
        result.setPaymentNo(paymentOrder.getPaymentNo());
        result.setPayType(request.getPayType());

        if ("WECHAT".equals(request.getPayType())) {
//            String codeUrl = createWechatPay(paymentOrder, appointment);
//            result.setCodeUrl(codeUrl);
        } else if ("ALIPAY".equals(request.getPayType())) {
            String payForm = createAlipay(paymentOrder, appointment);
            result.setPayForm(payForm);
        } else {
            throw new BusinessException("不支持的支付方式");
        }

        paymentOrderMapper.insert(paymentOrder);

        return result;
    }

    /**
     * 创建微信支付
     */
//    private String createWechatPay(PaymentOrder paymentOrder, Appointment appointment) {
//        if (nativePayService == null) {
//            throw new BusinessException("微信支付未配置");
//        }
//
//        PrepayRequest request = new PrepayRequest();
//        request.setAppid(payProperties.getWechat().getAppId());
//        request.setMchid(payProperties.getWechat().getMchId());
//        request.setDescription("挂号费-" + appointment.getDoctorName());
//        request.setOutTradeNo(paymentOrder.getPaymentNo());
//        request.setNotifyUrl(payProperties.getWechat().getNotifyUrl());
//
//        Amount amount = new Amount();
//        amount.setTotal(paymentOrder.getAmount().multiply(new BigDecimal("100")).intValue());
//        amount.setCurrency("CNY");
//        request.setAmount(amount);
//
//        PrepayResponse response = nativePayService.prepay(request);
//        return response.getCodeUrl();
//    }

    /**
     * 创建支付宝支付
     */
    private String createAlipay(PaymentOrder paymentOrder, Appointment appointment) {
        if (alipayClient == null) {
            throw new BusinessException("支付宝支付未配置");
        }

        try {
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            request.setNotifyUrl(payProperties.getAlipay().getNotifyUrl());
            request.setReturnUrl(payProperties.getAlipay().getReturnUrl());

            AlipayTradePagePayModel model = new AlipayTradePagePayModel();
            model.setOutTradeNo(paymentOrder.getPaymentNo());
            model.setSubject("挂号费-" + appointment.getDoctorName());
            model.setTotalAmount(paymentOrder.getAmount().toString());
            model.setProductCode("FAST_INSTANT_TRADE_PAY");
            model.setTimeoutExpress("30m");
            request.setBizModel(model);

            AlipayTradePagePayResponse response = alipayClient.pageExecute(request);
            return response.getBody();
        } catch (Exception e) {
            log.error("创建支付宝支付失败", e);
            throw new BusinessException("创建支付失败");
        }
    }

    @Override
    public PaymentOrder queryPaymentStatus(String paymentNo) {
        return paymentOrderMapper.selectOne(new LambdaQueryWrapper<PaymentOrder>()
                .eq(PaymentOrder::getPaymentNo, paymentNo));
    }

//    @Override
//    @Transactional
//    public String wechatNotify(HttpServletRequest request) {
//        if (notificationParser == null) {
//            log.error("微信支付未配置");
//            return "{\"code\":\"FAIL\",\"message\":\"未配置\"}";
//        }
//
//        try {
//            String body = getRequestBody(request);
//
//            RequestParam requestParam = new RequestParam.Builder()
//                    .serialNumber(request.getHeader("Wechatpay-Serial"))
//                    .nonce(request.getHeader("Wechatpay-Nonce"))
//                    .signature(request.getHeader("Wechatpay-Signature"))
//                    .timestamp(request.getHeader("Wechatpay-Timestamp"))
//                    .body(body)
//                    .build();
//
//            // 使用注入的 notificationParser
//            Transaction transaction = notificationParser.parse(requestParam, Transaction.class);
//
//            handleWechatPayResult(transaction);
//
//            return "{\"code\":\"SUCCESS\",\"message\":\"成功\"}";
//        } catch (Exception e) {
//            log.error("微信支付回调处理失败", e);
//            return "{\"code\":\"FAIL\",\"message\":\"处理失败\"}";
//        }
//    }
//
//    private void handleWechatPayResult(Transaction transaction) {
//        String paymentNo = transaction.getOutTradeNo();
//        String tradeNo = transaction.getTransactionId();
//
//        PaymentOrder paymentOrder = paymentOrderMapper.selectOne(new LambdaQueryWrapper<PaymentOrder>()
//                .eq(PaymentOrder::getPaymentNo, paymentNo));
//
//        if (paymentOrder == null || paymentOrder.getStatus() != 0) {
//            return;
//        }
//
//        if (Transaction.TradeStateEnum.SUCCESS.equals(transaction.getTradeState())) {
//            paymentOrder.setStatus(1);
//            paymentOrder.setTradeNo(tradeNo);
//            paymentOrder.setPayTime(LocalDateTime.now());
//            paymentOrderMapper.updateById(paymentOrder);
//
//            updateAppointmentPaid(paymentOrder.getAppointNo());
//        }
//    }

    @Override
    @Transactional
    public String alipayNotify(HttpServletRequest request) {
        log.info("支付宝回调开始");
        try {
            Map<String, String> params = getAlipayParams(request);

            boolean signVerified = AlipaySignature.rsaCheckV1(
                    params,
                    payProperties.getAlipay().getAlipayPublicKey(),
                    "UTF-8",
                    "RSA2");

            if (!signVerified) {
                log.error("支付宝回调验签失败");
                return "failure";
            }

            String tradeStatus = params.get("trade_status");
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                String paymentNo = params.get("out_trade_no");
                String tradeNo = params.get("trade_no");

                PaymentOrder paymentOrder = paymentOrderMapper.selectOne(
                        new LambdaQueryWrapper<PaymentOrder>()
                                .eq(PaymentOrder::getPaymentNo, paymentNo));

                if (paymentOrder != null && paymentOrder.getStatus() == 0) {
                    paymentOrder.setStatus(1);
                    paymentOrder.setTradeNo(tradeNo);
                    paymentOrder.setPayTime(LocalDateTime.now());
                    paymentOrder.setNotifyData(params.toString());
                    paymentOrderMapper.updateById(paymentOrder);

                    updateAppointmentPaid(paymentOrder.getAppointNo());
                }
            }

            return "success";
        } catch (Exception e) {
            log.error("支付宝回调处理失败", e);
            return "failure";
        }
    }

    private void updateAppointmentPaid(String appointNo) {
        Appointment appointment = appointmentService.getOne(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getAppointNo, appointNo));

        if (appointment != null) {
            log.info("预约订单 {} 支付成功", appointNo);
            // 可以在这里更新预约状态或发送通知
            appointment.setStatus(1);
            appointmentService.updateById(appointment);
        }
    }

    @Override
    @Transactional
    public void refund(String appointNo, String reason) {
        PaymentOrder paymentOrder = paymentOrderMapper.selectOne(new LambdaQueryWrapper<PaymentOrder>()
                .eq(PaymentOrder::getAppointNo, appointNo)
                .eq(PaymentOrder::getStatus, 1)
                .last("limit 1")); // ⬅️ 加上这一句，强制只取一条，防止报错

        if (paymentOrder == null) {
            throw new BusinessException("未找到可退款的支付订单");
        }

        RefundOrder refundOrder = new RefundOrder();
        refundOrder.setRefundNo(generateRefundNo());
        refundOrder.setPaymentNo(paymentOrder.getPaymentNo());
        refundOrder.setAppointNo(appointNo);
        refundOrder.setPatientId(paymentOrder.getPatientId());
        refundOrder.setRefundAmount(paymentOrder.getAmount());
        refundOrder.setReason(reason);
        refundOrder.setStatus(0);
        refundOrder.setCreateTime(LocalDateTime.now());

        if ("WECHAT".equals(paymentOrder.getPayType())) {
//            refundWechat(paymentOrder, refundOrder);
        } else if ("ALIPAY".equals(paymentOrder.getPayType())) {
            refundAlipay(paymentOrder, refundOrder);
        }

        refundOrderMapper.insert(refundOrder);

        paymentOrder.setStatus(2);
        paymentOrder.setRefundAmount(paymentOrder.getAmount());
        paymentOrder.setRefundTime(LocalDateTime.now());
        paymentOrderMapper.updateById(paymentOrder);

        Appointment appointment = appointmentService.getOne(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getAppointNo, appointNo));
        if (appointment != null) {
            // 假设 2 代表“已取消/已退款”，请根据你的字典表调整
            appointment.setStatus(4);
            appointmentService.updateById(appointment);
        }
    }

    /**
     * 微信退款
     */
//    private void refundWechat(PaymentOrder paymentOrder, RefundOrder refundOrder) {
//        if (refundService == null) {
//            throw new BusinessException("微信支付未配置");
//        }
//
//        try {
//            CreateRequest request = new CreateRequest();
//            request.setOutTradeNo(paymentOrder.getPaymentNo());
//            request.setOutRefundNo(refundOrder.getRefundNo());
//            request.setReason(refundOrder.getReason());
//
//            AmountReq amount = new AmountReq();
//            amount.setRefund(refundOrder.getRefundAmount().multiply(new BigDecimal("100")).longValue());
//            amount.setTotal(paymentOrder.getAmount().multiply(new BigDecimal("100")).longValue());
//            amount.setCurrency("CNY");
//            request.setAmount(amount);
//
//            Refund refund = refundService.create(request);
//
//            refundOrder.setTradeRefundNo(refund.getRefundId());
//            refundOrder.setStatus(1);
//            refundOrder.setRefundTime(LocalDateTime.now());
//        } catch (Exception e) {
//            log.error("微信退款失败", e);
//            refundOrder.setStatus(2);
//            throw new BusinessException("退款失败: " + e.getMessage());
//        }
//    }

    /**
     * 支付宝退款
     */
    private void refundAlipay(PaymentOrder paymentOrder, RefundOrder refundOrder) {
        if (alipayClient == null) {
            throw new BusinessException("支付宝支付未配置");
        }

        try {
            AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();

            AlipayTradeRefundModel model = new AlipayTradeRefundModel();
            model.setOutTradeNo(paymentOrder.getPaymentNo());
            model.setRefundAmount(refundOrder.getRefundAmount().toString());
            model.setRefundReason(refundOrder.getReason());
            model.setOutRequestNo(refundOrder.getRefundNo());
            request.setBizModel(model);

            AlipayTradeRefundResponse response = alipayClient.execute(request);

            if (response.isSuccess()) {
                refundOrder.setStatus(1);
                refundOrder.setRefundTime(LocalDateTime.now());
                refundOrder.setTradeRefundNo(response.getTradeNo());
            } else {
                refundOrder.setStatus(2);
                throw new BusinessException("退款失败: " + response.getSubMsg());
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("支付宝退款失败", e);
            refundOrder.setStatus(2);
            throw new BusinessException("退款失败");
        }
    }

    @Override
    public void closePayment(String paymentNo) {
        PaymentOrder paymentOrder = paymentOrderMapper.selectOne(new LambdaQueryWrapper<PaymentOrder>()
                .eq(PaymentOrder::getPaymentNo, paymentNo));

        if (paymentOrder != null && paymentOrder.getStatus() == 0) {
            paymentOrder.setStatus(3);
            paymentOrderMapper.updateById(paymentOrder);
        }
    }


    @Override
    public IPage<PaymentOrder> getPaymentPage(Integer pageNum, Integer pageSize, String orderNo, Integer status, LocalDate startDate, LocalDate endDate, String patientName) {
        Page<PaymentOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PaymentOrder> wrapper = new LambdaQueryWrapper<>();

        // 1. 基础条件
        if (StringUtils.hasText(orderNo)) {
            // 支持搜支付单号 OR 预约单号
            wrapper.and(w -> w.eq(PaymentOrder::getPaymentNo, orderNo)
                    .or()
                    .eq(PaymentOrder::getAppointNo, orderNo));
        }
        if (status != null) {
            wrapper.eq(PaymentOrder::getStatus, status);
        }
        // 日期范围查询 (支付时间)
        if (startDate != null) {
            wrapper.ge(PaymentOrder::getPayTime, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.le(PaymentOrder::getPayTime, endDate.plusDays(1).atStartOfDay());
        }

        // 2. 如果要按患者姓名搜索
        if (StringUtils.hasText(patientName)) {
            // 先去患者表查出 ID 列表
            List<Long> patientIds = patientMemberService.list(new LambdaQueryWrapper<PatientMember>()
                            .like(PatientMember::getName, patientName))
                    .stream().map(PatientMember::getId).collect(Collectors.toList());

            if (patientIds.isEmpty()) {
                // 没查到人，直接返回空页
                return page;
            }
            // in (1, 2, 3)
            wrapper.in(PaymentOrder::getPatientId, patientIds);
        }

        wrapper.orderByDesc(PaymentOrder::getCreateTime);

        // 3. 执行查询
        IPage<PaymentOrder> result = paymentOrderMapper.selectPage(page, wrapper);

        // 4. 填充患者姓名 (避免N+1查询)
        fillPaymentPatientInfo(result.getRecords());

        return result;
    }

    @Override
    public PaymentOrder getPaymentDetail(Long id) {
        PaymentOrder order = paymentOrderMapper.selectById(id);
        if (order != null) {
            PatientMember p = patientMemberService.getById(order.getPatientId());
            if (p != null) {
                order.setPatientName(p.getName());
                order.setPatientPhone(p.getPhone()); // 假设患者实体有 phone
            }
        }
        return order;
    }

    @Override
    public IPage<RefundOrder> getRefundPage(Integer pageNum, Integer pageSize, String refundNo, Integer status, LocalDate startDate, LocalDate endDate) {
        Page<RefundOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<RefundOrder> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(refundNo)) {
            wrapper.and(w -> w.eq(RefundOrder::getRefundNo, refundNo)
                    .or()
                    .eq(RefundOrder::getPaymentNo, refundNo));
        }
        if (status != null) {
            wrapper.eq(RefundOrder::getStatus, status);
        }
        if (startDate != null) {
            wrapper.ge(RefundOrder::getCreateTime, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.le(RefundOrder::getCreateTime, endDate.plusDays(1).atStartOfDay());
        }

        wrapper.orderByDesc(RefundOrder::getCreateTime);

        IPage<RefundOrder> result = refundOrderMapper.selectPage(page, wrapper);

        // 填充退款单的患者信息
        fillRefundPatientInfo(result.getRecords());

        return result;
    }

    @Override
    public RefundOrder getRefundDetail(Long id) {
        RefundOrder order = refundOrderMapper.selectById(id);
        if (order != null) {
            PatientMember p = patientMemberService.getById(order.getPatientId());
            if (p != null) {
                order.setPatientName(p.getName());
                order.setPatientPhone(p.getPhone());
            }
        }
        return order;
    }

    // --- 辅助方法：批量填充患者信息 ---

    private void fillPaymentPatientInfo(List<PaymentOrder> orders) {
        if (orders.isEmpty()) return;
        List<Long> pIds = orders.stream().map(PaymentOrder::getPatientId).collect(Collectors.toList());
        // 查出这些 ID 对应的患者 Map<Id, Patient>
        Map<Long, PatientMember> patientMap = patientMemberService.listByIds(pIds).stream()
                .collect(Collectors.toMap(PatientMember::getId, p -> p));

        orders.forEach(o -> {
            PatientMember p = patientMap.get(o.getPatientId());
            if (p != null) {
                o.setPatientName(p.getName());
                o.setPatientPhone(p.getPhone()); // 如果需要展示手机号
            }
        });
    }

    private void fillRefundPatientInfo(List<RefundOrder> orders) {
        if (orders.isEmpty()) return;
        List<Long> pIds = orders.stream().map(RefundOrder::getPatientId).collect(Collectors.toList());
        Map<Long, PatientMember> patientMap = patientMemberService.listByIds(pIds).stream()
                .collect(Collectors.toMap(PatientMember::getId, p -> p));

        orders.forEach(o -> {
            PatientMember p = patientMap.get(o.getPatientId());
            if (p != null) {
                o.setPatientName(p.getName());
                o.setPatientPhone(p.getPhone());
            }
        });
    }

    private PayResultVO buildPayResult(PaymentOrder order, Appointment appointment) {
        PayResultVO result = new PayResultVO();
        result.setPaymentNo(order.getPaymentNo());
        result.setPayType(order.getPayType());

        if ("WECHAT".equals(order.getPayType())) {
//            result.setCodeUrl(createWechatPay(order, appointment));
        } else if ("ALIPAY".equals(order.getPayType())) {
            result.setPayForm(createAlipay(order, appointment));
        }

        return result;
    }

    private String generatePaymentNo() {
        return "PAY" + IdUtil.getSnowflakeNextIdStr();
    }

    private String generateRefundNo() {
        return "REF" + IdUtil.getSnowflakeNextIdStr();
    }

    private String getRequestBody(HttpServletRequest request) throws Exception {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }

    private Map<String, String> getAlipayParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            StringBuilder valueStr = new StringBuilder();
            for (int i = 0; i < values.length; i++) {
                valueStr.append((i == values.length - 1) ? values[i] : values[i] + ",");
            }
            params.put(name, valueStr.toString());
        }
        return params;
    }
}