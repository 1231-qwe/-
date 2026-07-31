package com.archive.service;

import com.archive.dto.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 档案 Service
 *
 * @author archive-system
 */
public interface ArchiveService {

    /**
     * 分页查询档案列表
     *
     * @param queryDTO 查询条件
     * @return 档案分页结果
     */
    IPage<ArchiveVO> getArchivePage(ArchiveQueryDTO queryDTO);

    /**
     * 根据ID查询档案详情
     *
     * @param archiveId 档案ID
     * @return 档案视图对象
     */
    ArchiveVO getArchiveById(Long archiveId);

    /**
     * 新增档案
     *
     * @param archiveDTO 档案信息
     */
    void createArchive(ArchiveDTO archiveDTO);

    /**
     * 修改档案
     *
     * @param archiveDTO 档案信息
     */
    void updateArchive(ArchiveDTO archiveDTO);

    /**
     * 删除档案（软删除）
     *
     * @param archiveId 档案ID
     */
    void deleteArchive(Long archiveId);

    /**
     * 批量删除档案（软删除）
     *
     * @param ids 档案ID列表
     */
    void deleteArchives(List<Long> ids);

    /**
     * 批量导入档案
     *
     * @param file Excel文件
     * @return 导入结果
     */
    ArchiveImportResultVO importArchives(MultipartFile file);

    /**
     * 导出档案
     *
     * @param queryDTO 查询条件
     * @param ids      指定ID列表（为空则按条件导出）
     * @param response HTTP响应
     */
    void exportArchives(ArchiveQueryDTO queryDTO, List<Long> ids, HttpServletResponse response);

    /**
     * 下载导入模板
     *
     * @param response HTTP响应
     */
    void downloadTemplate(HttpServletResponse response);

    /**
     * 检查重复（同产品型号+同项目）
     *
     * @param productModel 产品型号
     * @param projectId    项目ID
     * @param archiveId    档案ID（编辑时排除自身，可为null）
     * @return 是否存在重复
     */
    boolean checkDuplicate(String productModel, Long projectId, Long archiveId);

    /**
     * 根据产品ID查询关联档案（双向关联查询）
     *
     * @param productId 产品ID
     * @return 档案列表
     */
    List<ArchiveVO> getArchivesByProductId(Long productId);

    /**
     * 根据项目ID查询关联档案（双向关联查询）
     *
     * @param projectId 项目ID
     * @return 档案列表
     */
    List<ArchiveVO> getArchivesByProjectId(Long projectId);
}
