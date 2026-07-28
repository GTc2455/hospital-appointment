package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("schedule")
@Schema(description = "排班实体")
public class Schedule implements Serializable {

    @Schema(description = "排班ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "医生ID")
    private Long doctorId;

    @Schema(description = "科室ID")
    private Long deptId;

    @Schema(description = "排班日期")
    private LocalDate scheduleDate;

    @Schema(description = "开始时间")
    private LocalDate startTime;

    @Schema(description = "结束时间")
    private LocalDate endTime;

    @Schema(description = "时段：1-上午，2-下午")
    private Integer timePeriod;

    @Schema(description = "可预约总数")
    private Integer totalNum;

    @Schema(description = "剩余可预约数")
    private Integer availableNum;

    @Schema(description = "状态：0-停诊，1-正常")
    private Integer status;

    @Schema(description = "删除标记")
    private Integer deleted;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // 非数据库字段
    @Schema(description = "医生姓名")
    @TableField(exist = false)
    private String doctorName;

    @Schema(description = "医生职称")
    @TableField(exist = false)
    private String doctorTitle;

    @Schema(description = "科室名称")
    @TableField(exist = false)
    private String departmentName;

    @Schema(description = "排班时段列表")
    @TableField(exist = false)
    private java.util.List<ScheduleItem> items;
}