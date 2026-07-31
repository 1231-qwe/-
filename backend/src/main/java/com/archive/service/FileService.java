package com.archive.service;

import com.archive.entity.Attachment;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件/附件 Service
 *
 * @author archive-system
 */
public interface FileService {

    /**
     * 上传附件
     *
     * @param file      文件
     * @param archiveId 档案ID
     * @param fileType  文件类型
     * @return 附件信息
     */
    Attachment uploadFile(MultipartFile file, Long archiveId, String fileType);

    /**
     * 根据档案ID查询附件列表
     *
     * @param archiveId 档案ID
     * @return 附件列表
     */
    List<Attachment> getAttachmentsByArchiveId(Long archiveId);

    /**
     * 根据附件ID查询附件
     *
     * @param attachmentId 附件ID
     * @return 附件信息
     */
    Attachment getAttachmentById(Long attachmentId);

    /**
     * 删除附件
     *
     * @param attachmentId 附件ID
     */
    void deleteAttachment(Long attachmentId);
}
