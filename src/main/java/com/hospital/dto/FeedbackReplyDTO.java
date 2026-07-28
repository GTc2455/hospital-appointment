package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FeedbackReplyDTO {

    @NotNull(message = "反馈ID不能为空")
    private Long id;

    @NotBlank(message = "回复内容不能为空")
    private String reply;

    /** 状态：2-已回复，3-已关闭 */
    private Integer status = 2;
}