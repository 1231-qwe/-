package com.archive.service.impl;

import com.archive.common.BusinessException;
import com.archive.entity.Attachment;
import com.archive.mapper.AttachmentMapper;
import com.archive.service.FileService;
import com.archive.utils.FileUploadUtils;
import com.archive.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文件/附件 Service 实现
 *
 * @author archive-system
 */
@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Autowired
    private AttachmentMapper attachmentMapper;

    @Autowired
    private FileUploadUtils fileUploadUtils;

    /**
     * 上传附件
     *
     * @param file      文件
     * @param archiveId 档案ID
     * @param fileType  文件类型
     * @return 附件信息
     */
    @Override
    public Attachment uploadFile(MultipartFile file, Long archiveId, String fileType) {
        // 使用FileUploadUtils保存文件
        String filePath = fileUploadUtils.uploadFile(file);

        // 创建Attachment实体
        Attachment attachment = new Attachment();
        attachment.setArchiveId(archiveId);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFilePath(filePath);
        attachment.setFileType(fileType);
        attachment.setFileSize(fileUploadUtils.getFileSize(filePath));
        attachment.setUploadedBy(SecurityUtils.getCurrentUserId());
        attachment.setUploadedAt(LocalDateTime.now());

        // 插入数据库
        attachmentMapper.insert(attachment);
        log.info("附件上传成功: fileName={}, archiveId={}", file.getOriginalFilename(), archiveId);

        return attachment;
    }

    /**
     * 根据档案ID查询附件列表
     *
     * @param archiveId 档案ID
     * @return 附件列表
     */
    @Override
    public List<Attachment> getAttachmentsByArchiveId(Long archiveId) {
        LambdaQueryWrapper<Attachment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attachment::getArchiveId, archiveId);
        wrapper.orderByDesc(Attachment::getUploadedAt);
        return attachmentMapper.selectList(wrapper);
    }

    /**
     * 根据附件ID查询附件
     *
     * @param attachmentId 附件ID
     * @return 附件信息
     */
    @Override
    public Attachment getAttachmentById(Long attachmentId) {
        Attachment attachment = attachmentMapper.selectById(attachmentId);
        if (attachment == null) {
            throw new BusinessException("附件不存在");
        }
        return attachment;
    }

    /**
     * 删除附件
     *
     * @param attachmentId 附件ID
     */
    @Override
    public void deleteAttachment(Long attachmentId) {
        // 先查询附件
        Attachment attachment = attachmentMapper.selectById(attachmentId);
        if (attachment == null) {
            throw new BusinessException("附件不存在");
        }

        // 删除物理文件
        fileUploadUtils.deleteFile(attachment.getFilePath());

        // 删除数据库记录
        attachmentMapper.deleteById(attachmentId);
        log.info("附件删除成功: attachmentId={}, fileName={}", attachmentId, attachment.getFileName());
    }
}
