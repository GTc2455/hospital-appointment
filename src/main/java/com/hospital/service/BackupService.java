package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.SysBackup;

public interface BackupService extends IService<SysBackup> {

    /**
     * 执行备份
     */
    SysBackup doBackup(String remark);

    /**
     * 分页查询备份记录
     */
    IPage<SysBackup> pageBackup(Integer pageNum, Integer pageSize);

    /**
     * 删除备份
     */
    void deleteBackup(Long id);

    /**
     * 恢复备份
     */
    void restoreBackup(Long id);

    /**
     * 下载备份
     */
    String getBackupPath(Long id);
}
