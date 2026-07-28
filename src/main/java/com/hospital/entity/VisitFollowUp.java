package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("visit_follow_up")
@Schema(description = "就诊回访记录实体")
public class VisitFollowUp implements Serializable {

    @Schema(description = "ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "预约ID")
    private Long appointId;

    @Schema(description = "就诊人ID")
    private Long patientId;

    @Schema(description = "回访人ID")
    private Long adminId;

    @Schema(description = "回访人姓名")
    private String adminName;

    @Schema(description = "联络状态：1-已接通，2-无人接听，3-拒接，4-号码错误")
    private Integer connectStatus;

    @Schema(description = "满意度：1-5分")
    private Integer satisfaction;

    @Schema(description = "回访内容")
    private String content;

    @Schema(description = "回访结果")
    private String result;

    @Schema(description = "下次计划回访时间")
    private LocalDateTime nextTime;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "逻辑删除")
    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;
}
