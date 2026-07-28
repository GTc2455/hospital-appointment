package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {

        Integer getQueueNumber(@Param("scheduleId") Long scheduleId);

        Appointment selectAppointmentById(@Param("id") Long id);

        /**
         * 查询已就诊(status=2)但表 visit_follow_up 中没有记录的预约
         */
        @Select("<script>" +
                        "SELECT a.*, d.name AS doctor_name, dep.name AS department_name " +
                        "FROM appointment a " +
                        "LEFT JOIN visit_follow_up v ON a.id = v.appoint_id " +
                        "LEFT JOIN doctor d ON a.doctor_id = d.id " +
                        "LEFT JOIN department dep ON a.dept_id = dep.id " +
                        "WHERE a.status = 1 " +
                        "AND v.id IS NULL " +
                        "<if test='startDate != null'> AND a.appoint_date &gt;= #{startDate} </if>" +
                        "<if test='endDate != null'> AND a.appoint_date &lt;= #{endDate} </if>" +
                        "ORDER BY a.appoint_date DESC" +
                        "</script>")
        IPage<Appointment> selectPendingFollowUp(Page<Appointment> page,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);
}