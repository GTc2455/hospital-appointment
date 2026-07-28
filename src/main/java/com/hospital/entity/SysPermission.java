package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("sys_permission")
@Schema(description = "权限")
public class SysPermission {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "父权限ID")
    private Long parentId;

    @Schema(description = "权限编码")
    private String permCode;

    @Schema(description = "权限名称")
    private String permName;

    @Schema(description = "类型：1-菜单，2-按钮，3-接口")
    private Integer permType;

    @Schema(description = "路由路径")
    private String path;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态")
    private Integer status;

    private LocalDateTime createTime;

    @TableField(exist = false)
    @Schema(description = "子权限")
    private List<SysPermission> children;
}