package com.hospital.service;

import com.hospital.dto.OverviewVO;

import java.util.Map;

public interface StatisticsService {

    /**
     * 获取首页概览数据
     */
    OverviewVO getOverview();

    /**
     * 预约统计
     */
    Map<String, Object> getAppointmentStats(String startDate, String endDate);

    /**
     * 收入统计
     */
    Map<String, Object> getIncomeStats(String startDate, String endDate);

    /**
     * 科室统计
     */
    Map<String, Object> getDeptStats();

    /**
     * 医生统计
     */
    Map<String, Object> getDoctorStats();
}