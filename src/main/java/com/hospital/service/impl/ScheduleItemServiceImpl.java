package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.ScheduleItem;
import com.hospital.mapper.ScheduleItemMapper;
import com.hospital.service.ScheduleItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScheduleItemServiceImpl extends ServiceImpl<ScheduleItemMapper, ScheduleItem>
        implements ScheduleItemService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateScheduleItems(Long scheduleId, LocalDate workDate, Integer timePeriod, Integer totalQuota) {
        // 定义上午和下午的时间范围
        LocalTime startTime;
        LocalTime endTime;

        if (timePeriod == 1) { // 上午 08:00 - 12:00
            startTime = LocalTime.of(8, 0);
        } else { // 下午 14:00 - 18:00
            startTime = LocalTime.of(14, 0);
        }

        // 计算共有多少个30分钟的时间段
        // 上午4小时=8个时段，下午4小时=8个时段
        int slots = 8;

        // 计算每个时间段的号源数 (平均分配，余数加到最后一个)
        int avgQuota = totalQuota / slots;
        int remainder = totalQuota % slots;

        List<ScheduleItem> items = new ArrayList<>();
        LocalTime current = startTime;

        for (int i = 0; i < slots; i++) {
            LocalTime next = current.plusMinutes(30);

            ScheduleItem item = new ScheduleItem();
            item.setScheduleId(scheduleId);
            item.setStartTime(current);
            item.setEndTime(next);

            int quota = avgQuota;
            if (i == slots - 1) {
                quota += remainder;
            }

            item.setTotalQuota(quota);
            item.setRemainingQuota(quota);
            item.setStatus(1);
            item.setCreateTime(LocalDateTime.now());
            item.setUpdateTime(LocalDateTime.now());

            items.add(item);
            current = next;
        }

        this.saveBatch(items);
    }

    @Override
    public List<ScheduleItem> listByScheduleId(Long scheduleId) {
        return this.list(new LambdaQueryWrapper<ScheduleItem>()
                .eq(ScheduleItem::getScheduleId, scheduleId)
                .orderByAsc(ScheduleItem::getStartTime));
    }
}
