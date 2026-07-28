package com.hospital.service.impl;

import com.hospital.dto.OverviewVO;
import com.hospital.dto.StatItemVO;
import com.hospital.mapper.StatisticsMapper;
import com.hospital.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final StatisticsMapper statisticsMapper;

    @Override
    public OverviewVO getOverview() {
        OverviewVO vo = new OverviewVO();

        // 基础统计（单次查询）
        vo.setTodayAppointments(statisticsMapper.countTodayAppointments());
        vo.setTodayIncome(statisticsMapper.sumTodayIncome());
        vo.setTotalUsers(statisticsMapper.countTotalUsers());
        vo.setTotalDoctors(statisticsMapper.countTotalDoctors());
        vo.setTotalAppointments(statisticsMapper.countTotalAppointments());
        vo.setPendingAppointments(statisticsMapper.countPendingAppointments());
        vo.setPendingComplaints(statisticsMapper.countPendingComplaints());

        // 趋势数据（填充缺失日期）
        vo.setAppointmentTrend(fillMissingDates(
                statisticsMapper.selectAppointmentTrend(7), 7, true));
        vo.setIncomeTrend(fillMissingDates(
                statisticsMapper.selectIncomeTrend(7), 7, false));

        return vo;
    }

    @Override
    public Map<String, Object> getAppointmentStats(String startDate, String endDate) {
        String start = startDate + " 00:00:00";
        String end = endDate + " 23:59:59";

        Map<String, Object> result = new HashMap<>();
        result.put("statusDistribution", statisticsMapper.selectAppointmentStatusStats(start, end));
        result.put("periodDistribution", statisticsMapper.selectAppointmentPeriodStats(start, end));
        result.put("dailyStats", statisticsMapper.selectDailyAppointmentStats(start, end));

        return result;
    }

    @Override
    public Map<String, Object> getIncomeStats(String startDate, String endDate) {
        String start = startDate + " 00:00:00";
        String end = endDate + " 23:59:59";

        Map<String, Object> result = new HashMap<>();
        result.put("totalIncome", statisticsMapper.sumIncome(start, end));
        result.put("refundAmount", statisticsMapper.sumRefund(start, end));
        result.put("dailyIncome", statisticsMapper.selectDailyIncomeStats(start, end));

        return result;
    }

    @Override
    public Map<String, Object> getDeptStats() {
        Map<String, Object> result = new HashMap<>();
        result.put("deptAppointments", statisticsMapper.selectDeptAppointmentRanking());
        result.put("deptScores", statisticsMapper.selectDeptScoreStats());
        return result;
    }

    @Override
    public Map<String, Object> getDoctorStats() {
        Map<String, Object> result = new HashMap<>();
        result.put("doctorRanking", statisticsMapper.selectDoctorAppointmentRanking(10));
        result.put("doctorScoreRanking", statisticsMapper.selectDoctorScoreRanking(10));
        return result;
    }

    /**
     * 填充缺失的日期数据
     *
     * @param data    原始数据
     * @param days    天数
     * @param isCount 是否是数量统计（否则是金额）
     */
    private List<StatItemVO> fillMissingDates(List<StatItemVO> data, int days, boolean isCount) {
        // 转换为 Map 方便查找
        Map<String, StatItemVO> dataMap = new HashMap<>();
        for (StatItemVO item : data) {
            dataMap.put(item.getName(), item);
        }

        // 生成完整日期列表
        List<StatItemVO> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (int i = days - 1; i >= 0; i--) {
            String date = LocalDate.now().minusDays(i).format(formatter);
            StatItemVO item = dataMap.get(date);

            if (item == null) {
                item = new StatItemVO();
                item.setName(date);
                if (isCount) {
                    item.setCount(0);
                } else {
                    item.setAmount(BigDecimal.ZERO);
                }
            }
            result.add(item);
        }

        return result;
    }
}