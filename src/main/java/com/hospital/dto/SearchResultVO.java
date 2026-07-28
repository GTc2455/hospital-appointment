package com.hospital.dto;

import com.hospital.entity.Article;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Schema(description = "聚合搜索结果")
public class SearchResultVO implements Serializable {

    @Schema(description = "匹配的医生列表")
    private List<Doctor> doctors;

    @Schema(description = "匹配的科室列表")
    private List<Department> departments;

    @Schema(description = "匹配的健康资讯列表")
    private List<Article> articles;
}