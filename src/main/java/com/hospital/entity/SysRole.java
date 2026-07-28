package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("sys_role")
@Schema(description = "角色")
public class SysRole {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "角色编码")
    private String roleCode;

    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "状态")
    private Integer status;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    @Schema(description = "权限ID列表")
    private List<Long> permissionIds;
}