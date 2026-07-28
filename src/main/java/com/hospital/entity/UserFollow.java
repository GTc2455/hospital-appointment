package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("user_follow")
@Schema(description = "用户关注")
public class UserFollow implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "被关注医生ID")
    private Long doctorId;

    @Schema(description = "关注时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}