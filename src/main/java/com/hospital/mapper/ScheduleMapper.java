package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {

    /**
     * 查询可预约排班列表
     */
    List<Schedule> selectAvailableSchedules(@Param("deptId") Long deptId,
                                            @Param("doctorId") Long doctorId,
                                            @Param("startTime") LocalDate startTime,
                                            @Param("endTime") LocalDate endTime);

    /**
     * 减少可预约数量
     */
    int decreaseAvailableNum(@Param("id") Long id);

    /**
     * 增加可预约数量
     */
    int increaseAvailableNum(@Param("id") Long id);
}