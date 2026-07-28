package com.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("feedback")
public class Feedback {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID（匿名则为空） */
    private Long userId;

    /** 反馈类型 */
    private String type;

    /** 反馈内容 */
    private String content;

    /** 图片地址（多个用逗号分隔） */
    private String images;

    /** 联系方式 */
    private String contact;

    /** 设备信息 */
    private String deviceInfo;

    /** APP版本 */
    private String appVersion;

    /** 状态：0-待处理，1-处理中，2-已回复，3-已关闭 */
    private Integer status;

    /** 优先级：0-普通，1-紧急 */
    private Integer priority;

    /** 管理员回复 */
    private String reply;

    /** 回复人ID */
    private Long replyUserId;

    /** 回复时间 */
    private LocalDateTime replyTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}