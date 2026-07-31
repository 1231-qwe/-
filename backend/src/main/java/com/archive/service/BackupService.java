package com.archive.service;

import com.archive.entity.BackupRecord;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

/**
 * 数据备份 Service
 *
 * @author archive-system
 */
public interface BackupService {

    /**
     * 手动备份
     *
     * @return 备份记录
     */
    BackupRecord backup();

    /**
     * 自动备份（定时任务调用）
     */
    void autoBackup();

    /**
     * 查询备份记录列表
     *
     * @return 备份记录列表
     */
    List<BackupRecord> getBackupList();

    /**
     * 下载备份文件
     *
     * @param backupId 备份ID
     * @param response HTTP响应
     */
    void downloadBackup(Long backupId, HttpServletResponse response);
}
