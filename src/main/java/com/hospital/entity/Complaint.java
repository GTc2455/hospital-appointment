package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("complaint")
@Schema(description = "投诉实体")
public class Complaint {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "投诉单号")
    private String complaintNo;

    @Schema(description = "投诉人ID")
    private Long patientId;

    @Schema(description = "被投诉医生ID")
    private Long doctorId;

    @Schema(description = "科室ID")
    private Long deptId;

    @Schema(description = "被投诉医生姓名")
    private String doctorName;

    @Schema(description = "科室名称")
    private String deptName;

    @Schema(description = "投诉理由")
    private String reason;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "是否匿名")
    private Integer isAnonymous;

    @Schema(description = "状态：0-待处理，1-处理中，2-已处理，3-已驳回")
    private Integer status;

    @Schema(description = "处理结果")
    private String handleResult;

    @Schema(description = "处理人ID")
    private Long handleBy;

    @Schema(description = "处理时间")
    private LocalDateTime handleTime;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 非数据库字段
    @TableField(exist = false)
    @Schema(description = "投诉人姓名")
    private String patientName;

    @TableField(exist = false)
    @Schema(description = "处理人姓名")
    private String handleByName;
}