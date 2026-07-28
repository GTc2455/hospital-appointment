package com.hospital.mapper;

import com.hospital.dto.StatItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface StatisticsMapper {

    // ==================== 概览统计 ====================

    /**
     * 今日预约数
     */
    Integer countTodayAppointments();

    /**
     * 今日收入
     */
    BigDecimal sumTodayIncome();

    /**
     * 总用户数
     */
    Integer countTotalUsers();

    /**
     * 总医生数
     */
    Integer countTotalDoctors();

    /**
     * 总预约数
     */
    Integer countTotalAppointments();

    /**
     * 待处理预约数
     */
    Integer countPendingAppointments();

    /**
     * 待处理投诉数
     */
    Integer countPendingComplaints();

    /**
     * 近N天预约趋势
     */
    List<StatItemVO> selectAppointmentTrend(@Param("days") Integer days);

    /**
     * 近N天收入趋势
     */
    List<StatItemVO> selectIncomeTrend(@Param("days") Integer days);

    // ==================== 预约统计 ====================

    /**
     * 预约状态分布
     */
    List<StatItemVO> selectAppointmentStatusStats(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    /**
     * 预约时段分布
     */
    List<StatItemVO> selectAppointmentPeriodStats(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    /**
     * 每日预约统计
     */
    List<StatItemVO> selectDailyAppointmentStats(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    // ==================== 收入统计 ====================

    /**
     * 时间段总收入
     */
    BigDecimal sumIncome(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    /**
     * 时间段退款金额
     */
    BigDecimal sumRefund(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    /**
     * 每日收入统计
     */
    List<StatItemVO> selectDailyIncomeStats(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    // ==================== 科室/医生统计 ====================

    /**
     * 科室预约排行
     */
    List<StatItemVO> selectDeptAppointmentRanking();

    /**
     * 科室评分统计
     */
    List<StatItemVO> selectDeptScoreStats();

    /**
     * 医生预约排行（前N）
     */
    List<StatItemVO> selectDoctorAppointmentRanking(@Param("limit") Integer limit);

    /**
     * 医生评分排行（前N）
     */
    List<StatItemVO> selectDoctorScoreRanking(@Param("limit") Integer limit);
}