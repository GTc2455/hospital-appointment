package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("article")
@Schema(description = "健康资讯")
public class Article implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "封面图")
    private String coverImg;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "内容(富文本)")
    private String content;

    @Schema(description = "标签")
    private String tags;

    @Schema(description = "浏览量")
    private Integer viewCount;

    @Schema(description = "状态")
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}