package com.archive.service.impl;

import com.archive.common.BusinessException;
import com.archive.entity.BackupRecord;
import com.archive.mapper.BackupRecordMapper;
import com.archive.service.BackupService;
import com.archive.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 数据备份 Service 实现
 *
 * @author archive-system
 */
@Slf4j
@Service
public class BackupServiceImpl implements BackupService {

    @Autowired
    private BackupRecordMapper backupRecordMapper;

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Value("${backup.dir}")
    private String backupDir;

    @Value("${mysqldump.path}")
    private String mysqldumpPath;

    /**
     * 手动备份
     *
     * @return 备份记录
     */
    @Override
    public BackupRecord backup() {
        return executeBackup("MANUAL", SecurityUtils.getCurrentUserId());
    }

    /**
     * 自动备份（定时任务调用）
     */
    @Override
    public void autoBackup() {
        executeBackup("AUTO", null);
    }

    /**
     * 查询备份记录列表
     *
     * @return 备份记录列表
     */
    @Override
    public List<BackupRecord> getBackupList() {
        LambdaQueryWrapper<BackupRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(BackupRecord::getCreatedAt);
        return backupRecordMapper.selectList(wrapper);
    }

    /**
     * 下载备份文件
     *
     * @param backupId 备份ID
     * @param response HTTP响应
     */
    @Override
    public void downloadBackup(Long backupId, HttpServletResponse response) {
        BackupRecord backupRecord = backupRecordMapper.selectById(backupId);
        if (backupRecord == null) {
            throw new BusinessException("备份记录不存在");
        }

        String filePath = backupRecord.getFilePath();
        File file = new File(filePath);
        if (!file.exists()) {
            throw new BusinessException("备份文件不存在");
        }

        // 设置响应头
        String fileName = file.getName();
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition",
                "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
        response.setContentLengthLong(file.length());

        // 写入文件流
        try (FileInputStream fis = new FileInputStream(file);
             OutputStream os = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.flush();
        } catch (IOException e) {
            log.error("下载备份文件失败: {}", e.getMessage());
            throw new BusinessException("下载备份文件失败: " + e.getMessage());
        }
    }

    /**
     * 执行备份
     *
     * @param backupType 备份类型：MANUAL-手动，AUTO-自动
     * @param createdBy    创建人ID
     * @return 备份记录
     */
    private BackupRecord executeBackup(String backupType, Long createdBy) {
        // 解析数据库连接信息
        String dbHost = parseJdbcUrlPart(dbUrl, "host");
        String dbPort = parseJdbcUrlPart(dbUrl, "port");
        String dbName = parseJdbcUrlPart(dbUrl, "database");

        // 生成备份文件名
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String backupFileName = "backup_" + dbName + "_" + timestamp + ".sql";

        // 确保备份目录存在
        File dir = new File(backupDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String backupFilePath = backupDir + File.separator + backupFileName;

        // 构建mysqldump命令
        ProcessBuilder processBuilder = new ProcessBuilder(
                mysqldumpPath,
                "-h", dbHost,
                "-P", dbPort,
                "-u", dbUsername,
                "-p" + dbPassword,
                dbName,
                "-r", backupFilePath
        );
        processBuilder.redirectErrorStream(true);

        BackupRecord backupRecord = new BackupRecord();
        backupRecord.setBackupType(backupType);
        backupRecord.setFilePath(backupFilePath);
        backupRecord.setCreatedBy(createdBy);
        backupRecord.setCreatedAt(LocalDateTime.now());

        try {
            log.info("开始执行数据库备份: type={}, database={}", backupType, dbName);
            Process process = processBuilder.start();
            int exitCode = process.waitFor();

            if (exitCode == 0) {
                File backupFile = new File(backupFilePath);
                backupRecord.setFileSize(backupFile.length());
                backupRecord.setStatus("SUCCESS");
                log.info("数据库备份成功: file={}, size={}bytes", backupFilePath, backupFile.length());
            } else {
                backupRecord.setFileSize(0L);
                backupRecord.setStatus("FAILED");
                log.error("数据库备份失败，mysqldump退出码: {}", exitCode);
            }

            process.destroy();
        } catch (IOException | InterruptedException e) {
            backupRecord.setFileSize(0L);
            backupRecord.setStatus("FAILED");
            log.error("数据库备份异常: {}", e.getMessage(), e);
        }

        // 记录备份结果
        backupRecordMapper.insert(backupRecord);
        return backupRecord;
    }

    /**
     * 从JDBC URL中解析数据库连接信息
     *
     * @param jdbcUrl JDBC URL
     * @param part    要解析的部分：host、port、database
     * @return 解析结果
     */
    private String parseJdbcUrlPart(String jdbcUrl, String part) {
        // JDBC URL格式: jdbc:mysql://host:port/database?params
        Pattern pattern = Pattern.compile("jdbc:mysql://([^:/]+)(?::(\\d+))?/([^?]+)");
        Matcher matcher = pattern.matcher(jdbcUrl);

        if (matcher.find()) {
            switch (part) {
                case "host":
                    return matcher.group(1);
                case "port":
                    return matcher.group(2) != null ? matcher.group(2) : "3306";
                case "database":
                    return matcher.group(3);
                default:
                    return "";
            }
        }

        // 如果解析失败，返回默认值
        switch (part) {
            case "host":
                return "localhost";
            case "port":
                return "3306";
            case "database":
                return "archive_db";
            default:
                return "";
        }
    }
}
