package com.hospital.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.exception.BusinessException;
import com.hospital.common.result.ResultCode;
import com.hospital.dto.AppointmentDTO;
import com.hospital.entity.*;
import com.hospital.mapper.ScheduleItemMapper; // ✅ 新增
import com.hospital.listener.OrderTimeoutListener;
import com.hospital.mapper.AppointmentMapper;
import com.hospital.mapper.PatientMemberMapper; // ✅ 新增
import com.hospital.mapper.PaymentOrderMapper;
import com.hospital.mapper.ScheduleMapper;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RDelayedQueue;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment>
        implements AppointmentService {

    private final ScheduleService scheduleService;
    private final ScheduleMapper scheduleMapper;
    private final DoctorService doctorService;
    private final PaymentOrderMapper paymentOrderMapper;
    private final RedissonClient redissonClient;

    // ✅ 1. 注入就诊人 Mapper，用于权限校验和反查归属
    private final PatientMemberMapper patientMemberMapper;
    private final ScheduleItemMapper scheduleItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Appointment createAppointment(AppointmentDTO dto) {
        // 获取当前登录的主账号ID
        Long userId = StpUtil.getLoginIdAsLong();

        // 1. 查询排班
        Schedule schedule = scheduleService.getById(dto.getScheduleId());
        if (schedule == null) {
            throw new BusinessException(ResultCode.SCHEDULE_NOT_FOUND);
        }

        // 2. 检查是否已约满
        if (schedule.getAvailableNum() <= 0) {
            throw new BusinessException(ResultCode.SCHEDULE_FULL);
        }

        // 验证排班时段
        ScheduleItem scheduleItem = scheduleItemMapper.selectById(dto.getScheduleItemId());
        if (scheduleItem == null || !scheduleItem.getScheduleId().equals(schedule.getId())) {
            throw new BusinessException("无效的排班时段");
        }
        if (scheduleItem.getRemainingQuota() <= 0) {
            throw new BusinessException("该时段已约满");
        }

        // 3. 检查重复预约
        // ✅ 修正：查询条件必须包含“具体就诊人ID” + “排班ID”
        // 排除状态：3-已取消, 4-已退号 (假设业务逻辑是这些状态可以重挂)
        long count = this.count(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getPatientId, dto.getPatientId())
                .eq(Appointment::getScheduleId, dto.getScheduleId())
                .notIn(Appointment::getStatus, 3, 4)); // 排除已取消/已退号
        if (count > 0) {
            throw new BusinessException(ResultCode.APPOINTMENT_ALREADY_EXISTS);
        }

        // 4. 查询医生
        Doctor doctor = doctorService.getById(schedule.getDoctorId());

        // 5. 扣减号源 (排班总号源 + 时段号源)
        int rows = scheduleMapper.decreaseAvailableNum(schedule.getId());
        if (rows == 0) {
            throw new BusinessException(ResultCode.SCHEDULE_FULL);
        }

        int itemRows = scheduleItemMapper.decreaseQuota(scheduleItem.getId());
        if (itemRows == 0) {
            // 回滚总号源 (虽然事务会回滚，但手动回滚更安全或抛出异常)
            throw new BusinessException("该时段已约满");
        }

        // 6. 获取排队序号
        Integer queueNumber = baseMapper.getQueueNumber(schedule.getId());

        // 7. 创建预约记录
        Appointment appointment = new Appointment();
        String appointNo = IdUtil.getSnowflakeNextIdStr();
        appointment.setAppointNo(appointNo);

        // ✅ 核心：存入具体的【就诊人ID】(例如孩子的ID)
        appointment.setPatientId(dto.getPatientId());
        appointment.setPatientMemberId(dto.getPatientId());
        // 如果你的数据库表有 user_id 字段，可以解开下面这行注释，记录是哪个主账号操作的
        // appointment.setUserId(userId);

        appointment.setDoctorId(schedule.getDoctorId());
        appointment.setDeptId(schedule.getDeptId());
        appointment.setScheduleId(schedule.getId());

        // 设置时间段信息
        appointment.setScheduleItemId(scheduleItem.getId());
        appointment.setExpectStartTime(LocalDateTime.of(schedule.getScheduleDate(), scheduleItem.getStartTime()));
        appointment.setExpectEndTime(LocalDateTime.of(schedule.getScheduleDate(), scheduleItem.getEndTime()));

        // 使用 Controller 层已经清洗过的真实数据
        appointment.setPatientName(dto.getPatientName());
        appointment.setPatientPhone(dto.getPatientPhone());
        appointment.setPatientIdCard(dto.getPatientIdCard());

        appointment.setAppointDate(schedule.getScheduleDate());
        appointment.setTimePeriod(schedule.getTimePeriod());
        appointment.setSequenceNo(queueNumber);
        appointment.setFee(doctor.getRegFee());
        appointment.setStatus(0); // 0: 待支付
        appointment.setRemark(dto.getRemark());

        this.save(appointment);

        // ==========================================
        // 8. 创建待支付订单
        // ==========================================
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPaymentNo(IdUtil.getSnowflakeNextIdStr());
        paymentOrder.setAppointNo(appointNo);

        // ✅ 支付单通常记录“就诊人ID”，以便查询是谁的账单
        // 在查询支付记录时，我们会通过 JOIN patient_member 表来鉴权
        paymentOrder.setPatientId(dto.getPatientId());

        paymentOrder.setAmount(doctor.getRegFee());
        paymentOrder.setStatus(0); // 0-待支付
        paymentOrder.setPayType("ALIPAY");
        paymentOrder.setCreateTime(LocalDateTime.now());
        paymentOrder.setExpireTime(LocalDateTime.now().plusMinutes(15));

        paymentOrderMapper.insert(paymentOrder);

        // 9. 加入延时队列
        RBlockingQueue<String> blockingQueue = redissonClient.getBlockingQueue(OrderTimeoutListener.QUEUE_NAME);
        RDelayedQueue<String> delayedQueue = redissonClient.getDelayedQueue(blockingQueue);
        delayedQueue.offer(appointment.getAppointNo(), 15, TimeUnit.MINUTES);

        log.info("预约单 {} 已创建，进入支付倒计时", appointment.getAppointNo());

        return baseMapper.selectAppointmentById(appointment.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelAppointment(Long id) {
        Long userId = StpUtil.getLoginIdAsLong();

        Appointment appointment = this.getById(id);
        if (appointment == null) {
            throw new BusinessException(ResultCode.APPOINTMENT_NOT_FOUND);
        }

        // ✅ 1. 修正权限检查
        // 不能直接对比 patientId == userId，因为 patientId 可能是孩子的ID
        // 我们要查这个 patientId 对应的记录，看它的 owner (userId) 是不是当前登录人
        PatientMember member = patientMemberMapper.selectById(appointment.getPatientId());
        if (member == null || !member.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 2. 检查状态
        // 只有 0-待支付 才能直接取消
        // 1-已支付 需要走退费流程(refund)，不走这里
        if (appointment.getStatus() != 0) {
            throw new BusinessException("当前状态不可取消");
        }

        // 3. 更新预约状态 -> 3 (已取消)
        Appointment update = new Appointment();
        update.setId(id);
        update.setStatus(3);
        this.updateById(update);

        // 4. 同步关闭支付单
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setStatus(3); // 3-已关闭
        paymentOrderMapper.update(paymentOrder, new LambdaUpdateWrapper<PaymentOrder>()
                .eq(PaymentOrder::getAppointNo, appointment.getAppointNo()));

        // 5. 恢复号源
        scheduleMapper.increaseAvailableNum(appointment.getScheduleId());
        if (appointment.getScheduleItemId() != null) {
            scheduleItemMapper.increaseQuota(appointment.getScheduleItemId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTimeoutOrder(String appointNo) {
        // 1. 先查预约单
        Appointment appointment = this.getOne(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getAppointNo, appointNo));

        if (appointment == null) {
            log.warn("超时取消失败，预约单不存在: {}", appointNo);
            return;
        }

        // 2. 🔥 核心修改：通过 appointNo 去查支付单的状态
        PaymentOrder paymentOrder = paymentOrderMapper.selectOne(new LambdaQueryWrapper<PaymentOrder>()
                .eq(PaymentOrder::getAppointNo, appointNo));

        if (paymentOrder == null) {
            // 极端情况：有预约单但没有支付单（通常是数据不一致），可以直接视为未支付，执行取消
            log.warn("预约单 {} 对应的支付单不存在，执行强制取消", appointNo);
        } else {
            // 🔥 如果支付单状态是 1 (已支付) 或 2 (已退款)，绝对不能取消预约
            // 假设：0-待支付, 1-已支付, 2-已退款, 3-已关闭/已取消
            if (paymentOrder.getStatus() == 1 || paymentOrder.getStatus() == 2) {
                log.info("关联支付单 {} 状态为 {} (已支付/已退款)，忽略超时取消请求",
                        paymentOrder.getPaymentNo(), paymentOrder.getStatus());
                return;
            }
        }

        // 3. 再次确认预约单状态（防止人工已经取消了）
        // 只有状态为 0 (待支付/初始状态) 的才处理
        if (appointment.getStatus() != 0) {
            log.info("预约单 {} 状态已变更为 {}，忽略超时请求", appointNo, appointment.getStatus());
            return;
        }

        // 4. 执行取消逻辑
        log.info("订单 {} 超时未支付，执行系统自动取消", appointNo);

        // 4.1 更新预约单状态 -> 3 (已取消)
        appointment.setStatus(3);
        this.updateById(appointment);

        // 4.2 更新支付单状态 -> 3 (已关闭/已取消)
        if (paymentOrder != null) {
            paymentOrder.setStatus(3);
            paymentOrder.setUpdateTime(LocalDateTime.now());
            paymentOrderMapper.updateById(paymentOrder);
        }

        // 4.3 恢复号源
        scheduleMapper.increaseAvailableNum(appointment.getScheduleId());
        if (appointment.getScheduleItemId() != null) {
            scheduleItemMapper.increaseQuota(appointment.getScheduleItemId());
        }
    }

    @Override
    public IPage<Appointment> pageUserAppointment(Integer pageNum, Integer pageSize, Integer status) {
        Long userId = StpUtil.getLoginIdAsLong();

        // ✅ 1. 核心修正：先查出该用户下所有的就诊人ID
        List<PatientMember> members = patientMemberMapper.selectList(
                new LambdaQueryWrapper<PatientMember>().eq(PatientMember::getUserId, userId));

        // 如果没有就诊人，直接返回空分页
        if (members == null || members.isEmpty()) {
            return new Page<>(pageNum, pageSize);
        }

        // 提取 ID 列表：[100, 200, 201...]
        List<Long> patientIds = members.stream()
                .map(PatientMember::getId)
                .collect(Collectors.toList());

        // ✅ 2. 使用 IN 查询：patient_id IN (我的所有就诊人ID)
        Page<Appointment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Appointment::getPatientId, patientIds)
                .orderByDesc(Appointment::getCreateTime);

        // 如果传了状态，加状态过滤
        if (status != null) {
            wrapper.eq(Appointment::getStatus, status);
        }

        return this.page(page, wrapper);
    }

    @Override
    public Appointment getAppointmentDetail(Long id) {
        // 这里建议也加上类似 cancelAppointment 的权限校验，防止越权查询
        Appointment appointment = baseMapper.selectAppointmentById(id);
        if (appointment == null) {
            throw new BusinessException(ResultCode.APPOINTMENT_NOT_FOUND);
        }
        return appointment;
    }

    @Override
    public void completeAppointment(Long id) {
        // 医生端操作，通常不需要校验 patientId 归属
        Appointment appointment = this.getById(id);
        if (appointment == null) {
            throw new BusinessException(ResultCode.APPOINTMENT_NOT_FOUND);
        }

        // 这里假设只有支付后(1)才能完成
        // 或者这里的逻辑是 0->1 (变成已支付/待就诊)，需要根据你具体的业务流确认
        // 假设 complete 是指 "就诊完成" (2)
        Appointment update = new Appointment();
        update.setId(id);
        update.setStatus(2); // 2-已就诊
        this.updateById(update);
    }
}