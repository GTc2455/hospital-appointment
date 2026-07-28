package com.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hospital.common.annotation.OperationLog;
import com.hospital.common.result.Result;
import com.hospital.entity.SysBackup;
import com.hospital.service.BackupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/admin/backup")
@RequiredArgsConstructor
@SaCheckRole("SUPER_ADMIN")
@Tag(name = "备份管理", description = "数据库备份")
public class BackupController {

    private final BackupService backupService;

    @GetMapping("/list")
    @Operation(summary = "备份记录列表")
    public Result<IPage<SysBackup>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(backupService.pageBackup(pageNum, pageSize));
    }

    @PostMapping("/do")
    @Operation(summary = "执行备份")
    @OperationLog(module = "备份管理", operation = "执行备份")
    public Result<SysBackup> doBackup(@RequestParam(required = false) String remark) {
        return Result.success(backupService.doBackup(remark));
    }

    @PostMapping("/restore/{id}")
    @Operation(summary = "恢复备份")
    @OperationLog(module = "备份管理", operation = "恢复备份")
    public Result<Void> restore(@PathVariable Long id) {
        backupService.restoreBackup(id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除备份")
    @OperationLog(module = "备份管理", operation = "删除备份")
    public Result<Void> delete(@PathVariable Long id) {
        backupService.deleteBackup(id);
        return Result.success();
    }

    @GetMapping("/download/{id}")
    @Operation(summary = "下载备份")
    public void download(@PathVariable Long id, HttpServletResponse response) {
        try {
            String filePath = backupService.getBackupPath(id);
            File file = new File(filePath);

            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition",
                    "attachment;filename=" + URLEncoder.encode(file.getName(), StandardCharsets.UTF_8));

            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[1024];
                int len;
                while ((len = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, len);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("下载失败: " + e.getMessage());
        }
    }
}