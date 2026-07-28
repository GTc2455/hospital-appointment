package com.hospital.dto;

import lombok.Data;

@Data
public class FeedbackQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private Long userId;
    private String type;
    private Integer status;
    private String keyword;
    private String startDate;
    private String endDate;
}