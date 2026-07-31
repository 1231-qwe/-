package com.archive.utils;

import com.archive.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件上传工具类
 * 保存文件到本地指定目录，返回相对路径
 *
 * @author archive-system
 */
@Slf4j
@Component
public class FileUploadUtils {

    @Value("${file.upload-dir}")
    private String uploadDir;

    /**
     * 上传文件
     *
     * @param file 上传的文件
     * @return 文件相对路径
     */
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        // 生成存储路径：按日期分目录
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String dirPath = uploadDir + File.separator + datePath;

        // 创建目录
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 生成新文件名（UUID + 原始扩展名）
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFileName = UUID.randomUUID().toString().replace("-", "") + extension;

        // 保存文件
        Path filePath = Paths.get(dirPath, newFileName);
        try {
            Files.copy(file.getInputStream(), filePath);
            log.info("文件上传成功: {}", filePath);
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage());
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }

        // 返回相对路径
        return datePath + "/" + newFileName;
    }

    /**
     * 获取文件绝对路径
     *
     * @param relativePath 相对路径
     * @return 绝对路径
     */
    public String getAbsolutePath(String relativePath) {
        return uploadDir + File.separator + relativePath.replace("/", File.separator);
    }

    /**
     * 获取文件大小
     *
     * @param relativePath 相对路径
     * @return 文件大小（字节）
     */
    public long getFileSize(String relativePath) {
        File file = new File(getAbsolutePath(relativePath));
        return file.exists() ? file.length() : 0;
    }

    /**
     * 删除文件
     *
     * @param relativePath 相对路径
     * @return 是否删除成功
     */
    public boolean deleteFile(String relativePath) {
        File file = new File(getAbsolutePath(relativePath));
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }
}
