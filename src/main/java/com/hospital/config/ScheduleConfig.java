package com.hospital.config;

import com.hospital.service.BackupService;
import com.hospital.service.SysLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Slf4j
@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class ScheduleConfig {

    private final BackupService backupService;
    private final SysLogService sysLogService;

    /**
     * 每天凌晨3点自动备份
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void autoBackup() {
        log.info("开始执行自动备份...");
        try {
            backupService.doBackup("系统自动备份");
            log.info("自动备份完成");
        } catch (Exception e) {
            log.error("自动备份失败", e);
        }
    }

    /**
     * 每周日凌晨4点清理30天前的日志
     */
    @Scheduled(cron = "0 0 4 ? * SUN")
    public void cleanLogs() {
        log.info("开始清理过期日志...");
        try {
            sysLogService.cleanLog(30);
            log.info("日志清理完成");
        } catch (Exception e) {
            log.error("日志清理失败", e);
        }
    }
}
