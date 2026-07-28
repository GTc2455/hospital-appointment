package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("evaluation")
@Schema(description = "评价实体")
public class Evaluation {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "预约单号")
    private String appointNo;

    @Schema(description = "患者ID")
    private Long patientId;

    @Schema(description = "医生ID")
    private Long doctorId;

    @Schema(description = "科室ID")
    private Long deptId;

    @Schema(description = "评分：1-5星")
    private Integer score;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "是否匿名")
    private Integer isAnonymous;

    @Schema(description = "回复内容")
    private String reply;

    @Schema(description = "回复时间")
    private LocalDateTime replyTime;

    @Schema(description = "状态：0-隐藏，1-显示")
    private Integer status;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 非数据库字段
    @TableField(exist = false)
    @Schema(description = "患者姓名")
    private String patientName;

    @TableField(exist = false)
    @Schema(description = "医生姓名")
    private String doctorName;

    @TableField(exist = false)
    @Schema(description = "科室名称")
    private String deptName;

    @TableField(exist = false)
    @Schema(description = "医生照片")
    private String doctorPhoto;

}