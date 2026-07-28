package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("department")
@Schema(description = "科室实体")
public class Department implements Serializable {

    @Schema(description = "科室ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "科室名称")
    private String name;

    @Schema(description = "科室编码")
    private String code;

    @Schema(description = "科室描述")
    private String description;

    @Schema(description = "父科室ID")
    private Long parentId;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-正常")
    private Integer status;

    @Schema(description = "删除标记")
    @TableLogic
    private Integer deleted;

    @Schema(description = "科室图标")
    private String icon; // 对应数据库字段

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}