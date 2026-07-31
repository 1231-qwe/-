package com.archive.controller;

import com.archive.aspect.Log;
import com.archive.common.OperationType;
import com.archive.common.Result;
import com.archive.entity.BackupRecord;
import com.archive.service.BackupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据备份 Controller
 *
 * @author archive-system
 */
@RestController
@RequestMapping("/api/backup")
@Tag(name = "数据备份管理", description = "数据库备份、备份记录查询与下载接口")
@PreAuthorize("hasRole('ADMIN')")
public class BackupController {

    @Autowired
    private BackupService backupService;

    /**
     * 手动备份
     *
     * @return 备份记录
     */
    @PostMapping
    @Operation(summary = "手动备份", description = "手动触发数据库备份")
    @Log(operationType = OperationType.CREATE, targetType = "Backup", description = "手动备份")
    public Result<BackupRecord> backup() {
        BackupRecord backupRecord = backupService.backup();
        return Result.success(backupRecord);
    }

    /**
     * 查询备份记录列表
     *
     * @return 备份记录列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询备份记录列表", description = "获取所有备份记录")
    public Result<List<BackupRecord>> getBackupList() {
        List<BackupRecord> list = backupService.getBackupList();
        return Result.success(list);
    }

    /**
     * 下载备份文件
     *
     * @param backupId 备份ID
     * @param response HTTP响应
     */
    @GetMapping("/download/{backupId}")
    @Operation(summary = "下载备份文件", description = "下载指定备份文件")
    public void downloadBackup(@PathVariable Long backupId, HttpServletResponse response) {
        backupService.downloadBackup(backupId, response);
    }
}
