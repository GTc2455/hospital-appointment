package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("doctor")
@Schema(description = "医生实体")
public class Doctor implements Serializable {

    @Schema(description = "医生ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "关联用户ID")
    private Long userId;

    @Schema(description = "所属科室ID")
    private Long deptId;

    @Schema(description = "工号")
    private String employeeNo;

    @Schema(description = "医生姓名")
    private String name;

    @Schema(description = "职称")
    private String title;

    @Schema(description = "专长")
    private String specialty;

    @Schema(description = "简介")
    private String introduction;

    @Schema(description = "头像")
    private String photo;

    @Schema(description = "挂号费")
    private BigDecimal regFee;

    @Schema(description = "状态：0-停诊，1-正常")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "删除标记")
    @TableLogic
    private Integer deleted;

    @Schema(description = "医生标签")
    private String tags;

    @Schema(description = "评分")
    private BigDecimal score;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "预约数量")
    private Integer appointmentCount;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // 非数据库字段
    @Schema(description = "科室名称")
    @TableField(exist = false)
    private String departmentName;
}