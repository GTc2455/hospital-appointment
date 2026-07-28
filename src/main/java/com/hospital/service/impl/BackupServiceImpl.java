package com.hospital.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.io.FileUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.common.exception.BusinessException;
import com.hospital.entity.SysBackup;
import com.hospital.mapper.SysBackupMapper;
import com.hospital.service.BackupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class BackupServiceImpl extends ServiceImpl<SysBackupMapper, SysBackup> implements BackupService {

    @Value("${backup.path:./backup}")
    private String backupPath;

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Override
    public SysBackup doBackup(String remark) {
        // 确保备份目录存在
        FileUtil.mkdir(backupPath);

        // 生成备份文件名
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "backup_" + timestamp + ".sql";
        String filePath = backupPath + File.separator + fileName;

        SysBackup backup = new SysBackup();
        backup.setFileName(fileName);
        backup.setFilePath(filePath);
        backup.setBackupType(1); // 手动备份
        backup.setRemark(remark);
        backup.setCreateBy(StpUtil.getLoginIdAsLong());
        backup.setCreateTime(LocalDateTime.now());

        try {
            // 解析数据库名
            String dbName = extractDbName(dbUrl);
            String host = extractHost(dbUrl);
            String port = extractPort(dbUrl);

            // 执行 mysqldump 命令
            String command = String.format(
                    "mysqldump -h%s -P%s -u%s -p%s %s > %s",
                    host, port, dbUsername, dbPassword, dbName, filePath
            );

            // Windows 使用 cmd，Linux 使用 sh
            ProcessBuilder pb;
            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("windows")) {
                pb = new ProcessBuilder("cmd", "/c", command);
            } else {
                pb = new ProcessBuilder("sh", "-c", command);
            }

            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode == 0) {
                File file = new File(filePath);
                backup.setFileSize(file.length());
                backup.setStatus(1);
                log.info("数据库备份成功: {}", filePath);
            } else {
                backup.setStatus(0);
                log.error("数据库备份失败，退出码: {}", exitCode);
            }

        } catch (Exception e) {
            backup.setStatus(0);
            log.error("数据库备份异常", e);
        }

        this.save(backup);

        // 格式化文件大小
        backup.setFileSizeStr(formatFileSize(backup.getFileSize()));

        return backup;
    }

    @Override
    public IPage<SysBackup> pageBackup(Integer pageNum, Integer pageSize) {
        Page<SysBackup> page = new Page<>(pageNum, pageSize);
        IPage<SysBackup> result = this.page(page, new LambdaQueryWrapper<SysBackup>()
                .orderByDesc(SysBackup::getCreateTime));

        // 格式化文件大小
        result.getRecords().forEach(b -> b.setFileSizeStr(formatFileSize(b.getFileSize())));

        return result;
    }

    @Override
    public void deleteBackup(Long id) {
        SysBackup backup = this.getById(id);
        if (backup == null) {
            throw new BusinessException("备份记录不存在");
        }

        // 删除文件
        FileUtil.del(backup.getFilePath());

        // 删除记录
        this.removeById(id);
    }

    @Override
    public void restoreBackup(Long id) {
        SysBackup backup = this.getById(id);
        if (backup == null || backup.getStatus() != 1) {
            throw new BusinessException("备份记录不存在或备份失败");
        }

        if (!FileUtil.exist(backup.getFilePath())) {
            throw new BusinessException("备份文件不存在");
        }

        try {
            String dbName = extractDbName(dbUrl);
            String host = extractHost(dbUrl);
            String port = extractPort(dbUrl);

            String command = String.format(
                    "mysql -h%s -P%s -u%s -p%s %s < %s",
                    host, port, dbUsername, dbPassword, dbName, backup.getFilePath()
            );

            ProcessBuilder pb;
            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("windows")) {
                pb = new ProcessBuilder("cmd", "/c", command);
            } else {
                pb = new ProcessBuilder("sh", "-c", command);
            }

            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new BusinessException("恢复失败");
            }

            log.info("数据库恢复成功: {}", backup.getFilePath());

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("数据库恢复异常", e);
            throw new BusinessException("恢复失败: " + e.getMessage());
        }
    }

    @Override
    public String getBackupPath(Long id) {
        SysBackup backup = this.getById(id);
        if (backup == null) {
            throw new BusinessException("备份记录不存在");
        }
        return backup.getFilePath();
    }

    private String extractDbName(String url) {
        // jdbc:mysql://localhost:3306/hospital_appointment?...
        String temp = url.substring(url.lastIndexOf("/") + 1);
        int idx = temp.indexOf("?");
        return idx > 0 ? temp.substring(0, idx) : temp;
    }

    private String extractHost(String url) {
        // jdbc:mysql://localhost:3306/...
        String temp = url.substring(url.indexOf("//") + 2);
        return temp.substring(0, temp.indexOf(":"));
    }

    private String extractPort(String url) {
        String temp = url.substring(url.indexOf("//") + 2);
        temp = temp.substring(temp.indexOf(":") + 1);
        return temp.substring(0, temp.indexOf("/"));
    }

    private String formatFileSize(Long size) {
        if (size == null || size == 0) return "0 B";
        String[] units = {"B", "KB", "MB", "GB"};
        int unit = 0;
        double s = size;
        while (s >= 1024 && unit < units.length - 1) {
            s /= 1024;
            unit++;
        }
        return String.format("%.2f %s", s, units[unit]);
    }
}