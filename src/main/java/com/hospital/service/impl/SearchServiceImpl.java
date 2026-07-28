package com.hospital.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hospital.dto.SearchResultVO;
import com.hospital.entity.Article;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.service.ArticleService;
import com.hospital.service.DepartmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private final DoctorService doctorService;
    private final DepartmentService departmentService;
    private final ArticleService articleService;

    @Override
    public SearchResultVO search(String keyword) {
        SearchResultVO result = new SearchResultVO();

        if (StrUtil.isBlank(keyword)) {
            // ... (保持原有的空处理) ...
            return result;
        }

        // 1. 并行查询医生
        CompletableFuture<List<Doctor>> doctorFuture = CompletableFuture.supplyAsync(() -> {
            List<Doctor> doctors = doctorService.list(new LambdaQueryWrapper<Doctor>()
                    .eq(Doctor::getStatus, 1)
                    .and(w -> w.like(Doctor::getName, keyword)
                            .or()
                            .like(Doctor::getSpecialty, keyword))
                    .last("limit 10"));

            // 🟢【核心修复】手动填充科室名称
            if (doctors != null && !doctors.isEmpty()) {
                // 1.1 提取所有医生的科室ID
                List<Long> deptIds = doctors.stream()
                        .map(Doctor::getDeptId)
                        .filter(java.util.Objects::nonNull)
                        .distinct()
                        .collect(java.util.stream.Collectors.toList());

                // 1.2 批量查询科室信息
                if (!deptIds.isEmpty()) {
                    List<Department> depts = departmentService.listByIds(deptIds);
                    // 转成 Map: <ID, Name>
                    java.util.Map<Long, String> deptMap = depts.stream()
                            .collect(java.util.stream.Collectors.toMap(Department::getId, Department::getName));

                    // 1.3 回填名称
                    for (Doctor doc : doctors) {
                        doc.setDepartmentName(deptMap.get(doc.getDeptId()));
                    }
                }
            }
            return doctors;
        });

        // 2. 并行查询科室 (保持不变)
        CompletableFuture<List<Department>> deptFuture = CompletableFuture.supplyAsync(() ->
                departmentService.list(new LambdaQueryWrapper<Department>()
                        .eq(Department::getStatus, 1)
                        .like(Department::getName, keyword)
                        .last("limit 5"))
        );

        // 3. 并行查询资讯 (保持不变)
        CompletableFuture<List<Article>> articleFuture = CompletableFuture.supplyAsync(() ->
                articleService.list(new LambdaQueryWrapper<Article>()
                        .eq(Article::getStatus, 1)
                        .like(Article::getTitle, keyword)
                        .orderByDesc(Article::getCreateTime)
                        .last("limit 5"))
        );

        try {
            CompletableFuture.allOf(doctorFuture, deptFuture, articleFuture).join();
            result.setDoctors(doctorFuture.get());
            result.setDepartments(deptFuture.get());
            result.setArticles(articleFuture.get());
        } catch (Exception e) {
            e.printStackTrace();
            // ... (异常处理保持不变) ...
        }

        return result;
    }
}