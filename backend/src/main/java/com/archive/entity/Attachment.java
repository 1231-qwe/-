package com.archive.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 附件表
 *
 * @author archive-system
 */
@Data
@TableName("attachment")
public class Attachment {

    /**
     * 附件ID
     */
    @TableId(type = IdType.AUTO)
    private Long attachmentId;

    /**
     * 档案ID
     */
    private Long archiveId;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 上传人ID
     */
    private Long uploadedBy;

    /**
     * 上传时间
     */
    private LocalDateTime uploadedAt;
}
