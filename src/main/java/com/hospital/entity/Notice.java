package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("notice")
@Schema(description = "系统公告")
public class Notice {

    @TableId(type = IdType.AUTO)
    @Schema(description = "公告ID")
    private Long id;

    @Schema(description = "公告标题")
    private String title;

    @Schema(description = "公告内容")
    private String content;

    /**
     * 公告类型：1-通知，2-公告，3-停诊通知
     */
    @Schema(description = "公告类型：1-通知，2-公告，3-停诊通知")
    private Integer type;

    /**
     * 状态：0-下架，1-发布
     */
    @Schema(description = "状态：0-下架，1-发布")
    private Integer status;

    @Schema(description = "发布时间")
    private LocalDateTime publishTime;

    @Schema(description = "创建人ID")
    private Long createBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    @Schema(description = "逻辑删除")
    private Integer deleted;
}