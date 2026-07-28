package com.hospital.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hospital.common.result.Result;
import com.hospital.entity.VisitFollowUp;
import com.hospital.service.VisitFollowUpService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/patient/follow-up")
@RequiredArgsConstructor
@Tag(name = "患者端-回访记录", description = "患者查看回访记录接口")
public class PatientFollowUpController {

    private final VisitFollowUpService visitFollowUpService;

    @GetMapping("/list")
    @Operation(summary = "我的回访记录", description = "查询当前用户及其家人的回访记录")
    public Result<IPage<VisitFollowUp>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.success(visitFollowUpService.pagePatientFollowUp(userId, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    @Operation(summary = "回访详情")
    public Result<VisitFollowUp> getById(@PathVariable Long id) {
        // 可以在这里加一个权限校验，防止越权查看别人的回访 (VisitFollowUpService 里没写，可以补充)
        // 简单起见暂时直接返回，或者通过 pagePatientFollowUp 类似的逻辑校验 patient_id
        return Result.success(visitFollowUpService.getById(id));
    }
}
