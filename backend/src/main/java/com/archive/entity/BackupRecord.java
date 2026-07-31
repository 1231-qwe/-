package com.archive.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 备份记录表
 *
 * @author archive-system
 */
@Data
@TableName("backup_record")
public class BackupRecord {

    /**
     * 备份ID
     */
    @TableId(type = IdType.AUTO)
    private Long backupId;

    /**
     * 备份类型
     */
    private String backupType;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 状态：SUCCESS-成功，FAILED-失败
     */
    private String status;

    /**
     * 创建人ID
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
