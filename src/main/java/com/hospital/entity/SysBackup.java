package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_backup")
@Schema(description = "备份记录")
public class SysBackup {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "文件路径")
    private String filePath;

    @Schema(description = "文件大小")
    private Long fileSize;

    @Schema(description = "备份类型：1-手动，2-自动")
    private Integer backupType;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    private Long createBy;
    private LocalDateTime createTime;

    @TableField(exist = false)
    @Schema(description = "文件大小(格式化)")
    private String fileSizeStr;
}