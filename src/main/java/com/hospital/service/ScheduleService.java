package com.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.dto.ScheduleDTO;
import com.hospital.entity.Schedule;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleService extends IService<Schedule> {

    /**
     * 查询可预约排班
     */
    List<Schedule> getAvailableSchedules(Long deptId, Long doctorId,
                                         LocalDate startTime, LocalDate endTime);

    /**
     * 创建排班
     */
    void createSchedule(ScheduleDTO scheduleDTO);

    /**
     * 批量创建排班（一周）
     */
    void batchCreateSchedule(Long doctorId, LocalDate startTime, Integer totalNum);
}