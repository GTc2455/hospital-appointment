package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.SysLog;
import com.hospital.mapper.SysLogMapper;
import com.hospital.service.SysLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {

    @Async
    @Override
    public void asyncSaveLog(SysLog sysLog) {
        try {
            this.save(sysLog);
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }
    }

    @Override
    public IPage<SysLog> pageLog(Integer pageNum, Integer pageSize, String module, String username, Integer status) {
        Page<SysLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();

        if (module != null && !module.isEmpty()) {
            wrapper.eq(SysLog::getModule, module);
        }
        if (username != null && !username.isEmpty()) {
            wrapper.like(SysLog::getUsername, username);
        }
        if (status != null) {
            wrapper.eq(SysLog::getStatus, status);
        }
        wrapper.orderByDesc(SysLog::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    public void cleanLog(Integer days) {
        LocalDateTime deadline = LocalDateTime.now().minusDays(days);
        this.remove(new LambdaQueryWrapper<SysLog>()
                .lt(SysLog::getCreateTime, deadline));
        log.info("清理{}天前的操作日志", days);
    }
}