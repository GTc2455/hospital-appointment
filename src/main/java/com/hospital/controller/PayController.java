package com.hospital.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.result.Result;
import com.hospital.dto.PayRequestDTO;
import com.hospital.dto.PayResultVO;
import com.hospital.dto.PaymentOrderVO;
import com.hospital.entity.PatientMember;
import com.hospital.entity.PaymentOrder;
import com.hospital.mapper.PatientMemberMapper;
import com.hospital.mapper.PaymentOrderMapper;
import com.hospital.service.PayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/pay")
@RequiredArgsConstructor
@Tag(name = "支付管理", description = "支付相关接口")
public class PayController {

    private final PayService payService;
    private final PaymentOrderMapper paymentOrderMapper;
    private final PatientMemberMapper patientMemberMapper;

    @PostMapping("/create")
    @Operation(summary = "创建支付订单")
    public Result<PayResultVO> createPayment(@Valid @RequestBody PayRequestDTO request) {
        return Result.success(payService.createPayment(request));
    }

    @GetMapping("/status/{paymentNo}")
    @Operation(summary = "查询支付状态")
    public Result<PaymentOrder> queryStatus(@PathVariable String paymentNo) {
        return Result.success(payService.queryPaymentStatus(paymentNo));
    }

    @GetMapping("/list")
    @Operation(summary = "我的缴费列表")
    public Result<IPage<PaymentOrderVO>> list( // ✅ 返回 VO 以便显示名字
                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize,
                                               @RequestParam(required = false) Integer status) {

        Long userId = StpUtil.getLoginIdAsLong();

        // 1. 【核心修复】先查出当前用户下所有的就诊人ID
        List<PatientMember> members = patientMemberMapper.selectList(
                new LambdaQueryWrapper<PatientMember>().eq(PatientMember::getUserId, userId)
        );

        // 如果该账号下没有任何就诊人，直接返回空
        if (members == null || members.isEmpty()) {
            return Result.success(new Page<>(pageNum, pageSize));
        }

        // 提取 ID 列表：[100, 200, 201...]
        List<Long> allPatientIds = members.stream()
                .map(PatientMember::getId)
                .collect(Collectors.toList());

        // 建立一个 ID -> Name 的映射 Map，方便后面填名字
        // Map<Long, String> nameMap = {200="张三", 201="李四"}
        Map<Long, String> nameMap = members.stream()
                .collect(Collectors.toMap(PatientMember::getId, PatientMember::getName));

        // 2. 查询支付订单 (使用 IN 查询)
        Page<PaymentOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PaymentOrder> wrapper = new LambdaQueryWrapper<>();

        // ✅ 关键：查询 patient_id 在我的家庭成员列表里的订单
        wrapper.in(PaymentOrder::getPatientId, allPatientIds)
                .orderByDesc(PaymentOrder::getCreateTime);

        // 处理状态过滤
        if (status != null) {
            wrapper.eq(PaymentOrder::getStatus, status);
        }

        IPage<PaymentOrder> orderPage = paymentOrderMapper.selectPage(page, wrapper);

        // 3. 将 Entity 转为 VO 并填充姓名
        // 这一步是为了让前端列表能显示 "就诊人：张三" 而不是 "就诊人：200"
        List<PaymentOrderVO> voList = orderPage.getRecords().stream().map(order -> {
            PaymentOrderVO vo = new PaymentOrderVO();
            BeanUtils.copyProperties(order, vo);

            // ✅ 从刚才的 Map 里直接取名字，不用再查数据库，性能高
            String name = nameMap.get(order.getPatientId());
            vo.setPatientName(name != null ? name : "未知");

            return vo;
        }).collect(Collectors.toList());

        // 4. 封装返回结果
        Page<PaymentOrderVO> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setRecords(voList);
        resultPage.setTotal(orderPage.getTotal());
        resultPage.setPages(orderPage.getPages());
        resultPage.setCurrent(orderPage.getCurrent());
        resultPage.setSize(orderPage.getSize());

        return Result.success(resultPage);
    }

    @PostMapping("/close/{paymentNo}")
    @Operation(summary = "关闭支付订单")
    public Result<Void> closePayment(@PathVariable String paymentNo) {
        payService.closePayment(paymentNo);
        return Result.success();
    }

    @PostMapping("/refund/{appointNo}")
    @Operation(summary = "申请退款")
    public Result<Void> refund(@PathVariable String appointNo,
                               @RequestParam(required = false) String reason) {
        payService.refund(appointNo, reason);
        return Result.success();
    }

    // ========== 支付回调（无需登录） ==========

//    @PostMapping("/wechat/notify")
//    @Operation(summary = "微信支付回调")
//    public String wechatNotify(HttpServletRequest request) {
//        return payService.wechatNotify(request);
//    }

    @PostMapping("/alipay/notify")
    @Operation(summary = "支付宝支付回调")
    public String alipayNotify(HttpServletRequest request) {
        return payService.alipayNotify(request);
    }
}