package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
public class FeedbackSubmitDTO {

    @NotBlank(message = "反馈类型不能为空")
    private String type;

    @NotBlank(message = "反馈内容不能为空")
    @Size(min = 10, max = 2000, message = "反馈内容需在10-2000字之间")
    private String content;

    /** 图片地址，多个用逗号分隔 */
    private String images;

    /** 联系方式 */
    private String contact;

    /** 设备信息 */
    private String deviceInfo;

    /** APP版本 */
    private String appVersion;
}