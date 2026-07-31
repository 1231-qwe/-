package com.archive.controller;

import com.archive.aspect.Log;
import com.archive.common.BusinessException;
import com.archive.common.OperationType;
import com.archive.common.Result;
import com.archive.entity.Attachment;
import com.archive.service.FileService;
import com.archive.utils.FileUploadUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 文件/附件 Controller
 *
 * @author archive-system
 */
@RestController
@RequestMapping("/api/file")
@Tag(name = "文件管理", description = "文件上传、下载、查询及删除接口")
public class FileController {

    @Autowired
    private FileService fileService;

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
    @PostMapping("/upload")
    @Operation(summary = "上传附件", description = "上传文件附件并关联档案")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    public Result<Attachment> uploadFile(@RequestParam("file") MultipartFile file,
                                         @RequestParam(required = false) Long archiveId,
                                         @RequestParam(required = false) String fileType) {
        Attachment attachment = fileService.uploadFile(file, archiveId, fileType);
        return Result.success(attachment);
    }

    /**
     * 根据档案ID查询附件列表
     *
     * @param archiveId 档案ID
     * @return 附件列表
     */
    @GetMapping("/list/{archiveId}")
    @Operation(summary = "查询档案附件列表", description = "根据档案ID查询关联的附件列表")
    public Result<List<Attachment>> getAttachmentsByArchiveId(@PathVariable Long archiveId) {
        List<Attachment> list = fileService.getAttachmentsByArchiveId(archiveId);
        return Result.success(list);
    }

    /**
     * 下载附件
     *
     * @param attachmentId 附件ID
     * @param response     HTTP响应
     * @throws IOException IO异常
     */
    @GetMapping("/download/{attachmentId}")
    @Operation(summary = "下载附件", description = "根据附件ID下载文件")
    public void downloadFile(@PathVariable Long attachmentId, HttpServletResponse response) throws IOException {
        // 查询附件信息
        Attachment attachment = fileService.getAttachmentById(attachmentId);
        if (attachment == null) {
            throw new BusinessException("附件不存在");
        }

        // 获取文件绝对路径
        String absolutePath = fileUploadUtils.getAbsolutePath(attachment.getFilePath());
        File file = new File(absolutePath);
        if (!file.exists()) {
            throw new BusinessException("文件不存在");
        }

        // 设置响应头
        response.setContentType("application/octet-stream");
        response.setCharacterEncoding("utf-8");
        String encodedFileName = URLEncoder.encode(attachment.getFileName(), StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename=" + encodedFileName);
        response.setContentLengthLong(file.length());

        // 写入文件到响应输出流
        try (FileInputStream fis = new FileInputStream(file);
             OutputStream os = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.flush();
        }
    }

    /**
     * 删除附件
     *
     * @param attachmentId 附件ID
     * @return 操作结果
     */
    @DeleteMapping("/{attachmentId}")
    @Operation(summary = "删除附件", description = "根据附件ID删除附件")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.DELETE, targetType = "Attachment", description = "删除附件")
    public Result<Void> deleteAttachment(@PathVariable Long attachmentId) {
        fileService.deleteAttachment(attachmentId);
        return Result.success();
    }
}
