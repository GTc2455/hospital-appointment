package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.exception.BusinessException;
import com.hospital.common.result.ResultCode;
import com.hospital.dto.ScheduleDTO;
import com.hospital.entity.Doctor;
import com.hospital.entity.Schedule;
import com.hospital.mapper.ScheduleMapper;
import com.hospital.service.DoctorService;
import com.hospital.service.ScheduleService;
import com.hospital.service.ScheduleItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl extends ServiceImpl<ScheduleMapper, Schedule>
        implements ScheduleService {

    private final DoctorService doctorService;
    private final ScheduleItemService scheduleItemService;

    @Override
    public List<Schedule> getAvailableSchedules(Long deptId, Long doctorId,
            LocalDate startTime, LocalDate endTime) {
        if (startTime == null) {
            startTime = LocalDate.now();
        }
        if (endTime == null) {
            endTime = startTime.plusDays(7);
        }
        List<Schedule> schedules = baseMapper.selectAvailableSchedules(deptId, doctorId, startTime, endTime);

        // 填充时间段信息
        if (schedules != null && !schedules.isEmpty()) {
            for (Schedule schedule : schedules) {
                schedule.setItems(scheduleItemService.listByScheduleId(schedule.getId()));
            }
        }
        return schedules;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createSchedule(ScheduleDTO scheduleDTO) {
        // 查询医生
        Doctor doctor = doctorService.getById(scheduleDTO.getDoctorId());
        if (doctor == null) {
            throw new BusinessException(ResultCode.DOCTOR_NOT_FOUND);
        }

        // 检查是否已存在
        long count = this.count(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getDoctorId, scheduleDTO.getDoctorId())
                .eq(Schedule::getScheduleDate, scheduleDTO.getScheduleDate())
                .eq(Schedule::getTimePeriod, scheduleDTO.getTimePeriod()));
        if (count > 0) {
            throw new BusinessException("该时段排班已存在");
        }

        // 创建排班
        Schedule schedule = new Schedule();
        schedule.setDoctorId(scheduleDTO.getDoctorId());
        schedule.setDeptId(doctor.getDeptId());
        schedule.setScheduleDate(scheduleDTO.getScheduleDate());
        schedule.setTimePeriod(scheduleDTO.getTimePeriod());
        schedule.setTotalNum(scheduleDTO.getTotalNum());
        schedule.setAvailableNum(scheduleDTO.getTotalNum());
        schedule.setStatus(1);

        this.save(schedule);

        // 生成时间段
        scheduleItemService.generateScheduleItems(schedule.getId(),
                schedule.getScheduleDate(),
                schedule.getTimePeriod(),
                schedule.getTotalNum());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCreateSchedule(Long doctorId, LocalDate startDate, Integer totalNum) {
        Doctor doctor = doctorService.getById(doctorId);
        if (doctor == null) {
            throw new BusinessException(ResultCode.DOCTOR_NOT_FOUND);
        }

        List<Schedule> schedules = new ArrayList<>();
        // 预生成对象以进行批量保存
        for (int i = 0; i < 7; i++) {
            LocalDate workDate = startDate.plusDays(i);
            // 上午
            schedules.add(createScheduleEntity(doctor, workDate, 1, totalNum));
            // 下午
            schedules.add(createScheduleEntity(doctor, workDate, 2, totalNum));
        }

        // 批量保存 Schedule
        this.saveBatch(schedules);

        // 逐个生成 Item
        for (Schedule schedule : schedules) {
            scheduleItemService.generateScheduleItems(schedule.getId(),
                    schedule.getScheduleDate(),
                    schedule.getTimePeriod(),
                    schedule.getTotalNum());
        }
    }

    private Schedule createScheduleEntity(Doctor doctor, LocalDate workDate,
            Integer workTime, Integer totalNum) {
        Schedule schedule = new Schedule();
        schedule.setDoctorId(doctor.getId());
        schedule.setDeptId(doctor.getDeptId());
        schedule.setScheduleDate(workDate);
        schedule.setTimePeriod(workTime);
        schedule.setTotalNum(totalNum);
        schedule.setAvailableNum(totalNum);
        schedule.setStatus(1);
        return schedule;
    }

    @Override
    public Schedule getById(java.io.Serializable id) {
        Schedule schedule = super.getById(id);
        if (schedule != null) {
            schedule.setItems(scheduleItemService.listByScheduleId(schedule.getId()));
        }
        return schedule;
    }
}