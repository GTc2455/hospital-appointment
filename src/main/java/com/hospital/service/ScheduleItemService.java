package com.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.ScheduleItem;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleItemService extends IService<ScheduleItem> {

    /**
     * 根据排班ID生成时间段
     * 
     * @param scheduleId 排班ID
     * @param workDate   工作日期
     * @param timePeriod 时段：1-上午，2-下午
     * @param totalQuota 总号源
     */
    void generateScheduleItems(Long scheduleId, LocalDate workDate, Integer timePeriod, Integer totalQuota);

    /**
     * 根据排班ID查询时间段列表
     */
    List<ScheduleItem> listByScheduleId(Long scheduleId);
}
