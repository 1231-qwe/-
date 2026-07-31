package com.archive.controller;

import com.archive.aspect.Log;
import com.archive.common.OperationType;
import com.archive.common.Result;
import com.archive.dto.ArchiveDTO;
import com.archive.dto.ArchiveImportResultVO;
import com.archive.dto.ArchiveQueryDTO;
import com.archive.dto.ArchiveVO;
import com.archive.service.ArchiveService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 档案 Controller
 *
 * @author archive-system
 */
@RestController
@RequestMapping("/api/archive")
@Tag(name = "档案管理", description = "档案增删改查、导入导出等接口")
public class ArchiveController {

    @Autowired
    private ArchiveService archiveService;

    /**
     * 分页查询档案列表
     *
     * @param queryDTO 查询条件
     * @return 档案分页结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询档案列表", description = "支持按关键字、分类、价格、日期等条件查询")
    public Result<IPage<ArchiveVO>> getArchivePage(ArchiveQueryDTO queryDTO) {
        IPage<ArchiveVO> page = archiveService.getArchivePage(queryDTO);
        return Result.success(page);
    }

    /**
     * 根据ID查询档案详情
     *
     * @param archiveId 档案ID
     * @return 档案视图对象
     */
    @GetMapping("/{archiveId}")
    @Operation(summary = "根据ID查询档案详情", description = "获取档案详细信息")
    public Result<ArchiveVO> getArchiveById(@PathVariable Long archiveId) {
        ArchiveVO archiveVO = archiveService.getArchiveById(archiveId);
        return Result.success(archiveVO);
    }

    /**
     * 新增档案
     *
     * @param archiveDTO 档案信息
     * @return 操作结果
     */
    @PostMapping
    @Operation(summary = "新增档案", description = "新增一条档案记录")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.CREATE, targetType = "Archive", description = "新增档案")
    public Result<Void> createArchive(@Valid @RequestBody ArchiveDTO archiveDTO) {
        archiveService.createArchive(archiveDTO);
        return Result.success();
    }

    /**
     * 修改档案
     *
     * @param archiveDTO 档案信息
     * @return 操作结果
     */
    @PutMapping
    @Operation(summary = "修改档案", description = "修改档案记录")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.UPDATE, targetType = "Archive", description = "修改档案")
    public Result<Void> updateArchive(@Valid @RequestBody ArchiveDTO archiveDTO) {
        archiveService.updateArchive(archiveDTO);
        return Result.success();
    }

    /**
     * 删除档案
     *
     * @param archiveId 档案ID
     * @return 操作结果
     */
    @DeleteMapping("/{archiveId}")
    @Operation(summary = "删除档案", description = "软删除一条档案记录")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.DELETE, targetType = "Archive", description = "删除档案")
    public Result<Void> deleteArchive(@PathVariable Long archiveId) {
        archiveService.deleteArchive(archiveId);
        return Result.success();
    }

    /**
     * 批量删除档案
     *
     * @param ids 档案ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除档案", description = "软删除多条档案记录")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.DELETE, targetType = "Archive", description = "批量删除档案")
    public Result<Void> deleteArchives(@RequestBody List<Long> ids) {
        archiveService.deleteArchives(ids);
        return Result.success();
    }

    /**
     * 导入档案
     *
     * @param file Excel文件
     * @return 导入结果
     */
    @PostMapping("/import")
    @Operation(summary = "导入档案", description = "通过Excel批量导入档案")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.IMPORT, targetType = "Archive", description = "导入档案")
    public Result<ArchiveImportResultVO> importArchives(@RequestParam("file") MultipartFile file) {
        ArchiveImportResultVO result = archiveService.importArchives(file);
        return Result.success(result);
    }

    /**
     * 导出档案
     *
     * @param queryDTO 查询条件
     * @param ids      指定ID列表（为空则按条件导出）
     * @param response HTTP响应
     */
    @GetMapping("/export")
    @Operation(summary = "导出档案", description = "按条件或指定ID导出档案Excel")
    @Log(operationType = OperationType.EXPORT, targetType = "Archive", description = "导出档案")
    public void exportArchives(ArchiveQueryDTO queryDTO,
                               @RequestParam(required = false) List<Long> ids,
                               HttpServletResponse response) {
        archiveService.exportArchives(queryDTO, ids, response);
    }

    /**
     * 下载导入模板
     *
     * @param response HTTP响应
     */
    @GetMapping("/template")
    @Operation(summary = "下载导入模板", description = "下载档案Excel导入模板")
    public void downloadTemplate(HttpServletResponse response) {
        archiveService.downloadTemplate(response);
    }

    /**
     * 检查重复（同产品型号+同项目）
     *
     * @param productModel 产品型号
     * @param projectId    项目ID
     * @param archiveId    档案ID（编辑时排除自身）
     * @return 是否存在重复
     */
    @GetMapping("/check-duplicate")
    @Operation(summary = "检查档案重复", description = "检查同产品型号+同项目的档案是否已存在")
    public Result<Boolean> checkDuplicate(@RequestParam String productModel,
                                          @RequestParam Long projectId,
                                          @RequestParam(required = false) Long archiveId) {
        boolean duplicate = archiveService.checkDuplicate(productModel, projectId, archiveId);
        return Result.success(duplicate);
    }

    /**
     * 根据产品ID查询关联档案
     *
     * @param productId 产品ID
     * @return 档案列表
     */
    @GetMapping("/product/{productId}")
    @Operation(summary = "根据产品ID查询关联档案", description = "查询指定产品关联的档案列表")
    public Result<List<ArchiveVO>> getArchivesByProductId(@PathVariable Long productId) {
        List<ArchiveVO> list = archiveService.getArchivesByProductId(productId);
        return Result.success(list);
    }

    /**
     * 根据项目ID查询关联档案
     *
     * @param projectId 项目ID
     * @return 档案列表
     */
    @GetMapping("/project/{projectId}")
    @Operation(summary = "根据项目ID查询关联档案", description = "查询指定项目关联的档案列表")
    public Result<List<ArchiveVO>> getArchivesByProjectId(@PathVariable Long projectId) {
        List<ArchiveVO> list = archiveService.getArchivesByProjectId(projectId);
        return Result.success(list);
    }
}
