package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("appointment")
@Schema(description = "预约实体")
public class Appointment implements Serializable {

    @Schema(description = "预约ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "预约单号")
    private String appointNo;

    @Schema(description = "患者ID")
    private Long patientId;

    @Schema(description = "就诊人Id")
    private Long patientMemberId;

    @Schema(description = "医生ID")
    private Long doctorId;

    @Schema(description = "科室ID")
    private Long deptId;

    @Schema(description = "排班ID")
    private Long scheduleId;

    @Schema(description = "预约日期")
    private LocalDate appointDate;

    @Schema(description = "预约时段：1-上午，2-下午")
    private Integer timePeriod;

    @Schema(description = "排班时段ID")
    private Long scheduleItemId;

    @Schema(description = "预计开始时间")
    private LocalDateTime expectStartTime;

    @Schema(description = "预计结束时间")
    private LocalDateTime expectEndTime;

    @Schema(description = "就诊人姓名")
    private String patientName;

    @Schema(description = "就诊人手机")
    private String patientPhone;

    @Schema(description = "就诊人身份证")
    private String patientIdCard;

    @Schema(description = "排队序号")
    private Integer sequenceNo;

    @Schema(description = "挂号费")
    private BigDecimal fee;

    @Schema(description = "状态：0-待就诊，1-已就诊，2-已取消，3-已过期")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "删除标记")
    @TableLogic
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

    @Schema(description = "科室名称")
    @TableField(exist = false)
    private String departmentName;
}