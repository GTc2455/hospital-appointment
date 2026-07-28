package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.SysLog;

public interface SysLogService extends IService<SysLog> {

    /**
     * 异步保存日志
     */
    void asyncSaveLog(SysLog sysLog);

    /**
     * 分页查询日志
     */
    IPage<SysLog> pageLog(Integer pageNum, Integer pageSize, String module, String username, Integer status);

    /**
     * 清理日志
     */
    void cleanLog(Integer days);
}