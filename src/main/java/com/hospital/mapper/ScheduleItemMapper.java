package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.ScheduleItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ScheduleItemMapper extends BaseMapper<ScheduleItem> {

    @Update("UPDATE schedule_item SET remaining_quota = remaining_quota - 1 " +
            "WHERE id = #{id} AND remaining_quota > 0")
    int decreaseQuota(@Param("id") Long id);

    @Update("UPDATE schedule_item SET remaining_quota = remaining_quota + 1 " +
            "WHERE id = #{id}")
    int increaseQuota(@Param("id") Long id);
}
