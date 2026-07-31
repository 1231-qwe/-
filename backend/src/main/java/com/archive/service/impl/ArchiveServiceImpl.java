package com.archive.service.impl;

import com.archive.common.BusinessException;
import com.archive.common.OperationType;
import com.archive.dto.ArchiveDTO;
import com.archive.dto.ArchiveExcelVO;
import com.archive.dto.ArchiveImportResultVO;
import com.archive.dto.ArchiveQueryDTO;
import com.archive.dto.ArchiveVO;
import com.archive.entity.Archive;
import com.archive.entity.Product;
import com.archive.entity.ProductCategory;
import com.archive.entity.Project;
import com.archive.mapper.ArchiveMapper;
import com.archive.mapper.AttachmentMapper;
import com.archive.mapper.ProductCategoryMapper;
import com.archive.mapper.ProductMapper;
import com.archive.mapper.ProjectMapper;
import com.archive.service.ArchiveService;
import com.archive.service.OperationLogService;
import com.archive.utils.ExcelUtils;
import com.archive.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 档案 Service 实现类
 *
 * @author archive-system
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArchiveServiceImpl implements ArchiveService {

    private final ArchiveMapper archiveMapper;
    private final ProductMapper productMapper;
    private final ProjectMapper projectMapper;
    private final ProductCategoryMapper productCategoryMapper;
    private final AttachmentMapper attachmentMapper;
    private final OperationLogService operationLogService;
    private final ExcelUtils excelUtils;
    private final ObjectMapper objectMapper;

    /**
     * 分页查询档案列表
     */
    @Override
    public IPage<ArchiveVO> getArchivePage(ArchiveQueryDTO queryDTO) {
        int pageNum = queryDTO.getPageNum() != null ? queryDTO.getPageNum() : 1;
        int pageSize = queryDTO.getPageSize() != null ? queryDTO.getPageSize() : 10;
        Page<ArchiveVO> page = new Page<>(pageNum, pageSize);
        // 默认只查有效记录
        if (queryDTO.getStatus() == null) {
            queryDTO.setStatus(1);
        }
        return archiveMapper.selectArchivePage(page, queryDTO);
    }

    /**
     * 根据ID查询档案详情
     */
    @Override
    public ArchiveVO getArchiveById(Long archiveId) {
        ArchiveVO archive = archiveMapper.selectArchiveDetailById(archiveId);
        if (archive == null) {
            throw new BusinessException("档案不存在");
        }
        return archive;
    }

    /**
     * 新增档案
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createArchive(ArchiveDTO archiveDTO) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        // 根据productModel查/创建产品
        Product product = findOrCreateProduct(archiveDTO.getProductModel(),
                archiveDTO.getProductName(), archiveDTO.getCategoryId(), currentUserId);

        // 根据projectName查/创建项目
        Project project = findOrCreateProject(archiveDTO.getProjectName(),
                archiveDTO.getProjectCode(), archiveDTO.getProjectLeader(), currentUserId);

        // 检查重复
        Archive existing = archiveMapper.checkDuplicate(product.getProductId(), project.getProjectId());
        if (existing != null) {
            throw new BusinessException("该产品在此项目中已存在档案记录");
        }

        // 创建档案
        Archive archive = new Archive();
        archive.setProductId(product.getProductId());
        archive.setProjectId(project.getProjectId());
        archive.setStandardPrice(archiveDTO.getStandardPrice());
        archive.setRemarks(archiveDTO.getRemarks());
        archive.setStatus(1);
        archive.setCreatedBy(currentUserId);
        archive.setCreatedAt(LocalDateTime.now());
        archiveMapper.insert(archive);

        // 记录操作日志
        operationLogService.recordLog(currentUserId, OperationType.CREATE.getCode(),
                "ARCHIVE", archive.getArchiveId(), "新增档案",
                null, toJson(archive));
    }

    /**
     * 修改档案
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateArchive(ArchiveDTO archiveDTO) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        // 查现有档案
        Archive archive = archiveMapper.selectById(archiveDTO.getArchiveId());
        if (archive == null) {
            throw new BusinessException("档案不存在");
        }

        // 保存旧值
        String oldValue = toJson(archive);

        // 如果productModel变了, 查/创建product
        Long productId = archive.getProductId();
        Product currentProduct = productMapper.selectById(archive.getProductId());
        if (currentProduct == null || !archiveDTO.getProductModel().equals(currentProduct.getProductModel())) {
            Product product = findOrCreateProduct(archiveDTO.getProductModel(),
                    archiveDTO.getProductName(), archiveDTO.getCategoryId(), currentUserId);
            productId = product.getProductId();
        }

        // 如果projectName变了, 查/创建project
        Long projectId = archive.getProjectId();
        Project currentProject = projectMapper.selectById(archive.getProjectId());
        if (currentProject == null || !archiveDTO.getProjectName().equals(currentProject.getProjectName())) {
            Project project = findOrCreateProject(archiveDTO.getProjectName(),
                    archiveDTO.getProjectCode(), archiveDTO.getProjectLeader(), currentUserId);
            projectId = project.getProjectId();
        }

        // 检查新的(productId, projectId)是否与其他记录冲突(排除自己)
        Archive duplicate = archiveMapper.checkDuplicate(productId, projectId);
        if (duplicate != null && !duplicate.getArchiveId().equals(archiveDTO.getArchiveId())) {
            throw new BusinessException("该产品在此项目中已存在档案记录");
        }

        // 更新archive字段
        archive.setProductId(productId);
        archive.setProjectId(projectId);
        archive.setStandardPrice(archiveDTO.getStandardPrice());
        archive.setRemarks(archiveDTO.getRemarks());
        archive.setUpdatedBy(currentUserId);
        archive.setUpdatedAt(LocalDateTime.now());
        archiveMapper.updateById(archive);

        // 记录操作日志(含old/new value)
        operationLogService.recordLog(currentUserId, OperationType.UPDATE.getCode(),
                "ARCHIVE", archive.getArchiveId(), "修改档案",
                oldValue, toJson(archive));
    }

    /**
     * 删除档案（软删除）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArchive(Long archiveId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        Archive archive = archiveMapper.selectById(archiveId);
        if (archive == null) {
            throw new BusinessException("档案不存在");
        }

        String oldValue = toJson(archive);

        archive.setStatus(0);
        archive.setUpdatedBy(currentUserId);
        archive.setUpdatedAt(LocalDateTime.now());
        archiveMapper.updateById(archive);

        operationLogService.recordLog(currentUserId, OperationType.DELETE.getCode(),
                "ARCHIVE", archiveId, "删除档案",
                oldValue, toJson(archive));
    }

    /**
     * 批量删除档案（软删除）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArchives(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            deleteArchive(id);
        }
    }

    /**
     * 批量导入档案
     */
    @Override
    public ArchiveImportResultVO importArchives(MultipartFile file) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        ArchiveImportResultVO result = new ArchiveImportResultVO();

        // 读取Excel文件
        List<ArchiveExcelVO> dataList;
        try {
            dataList = excelUtils.readExcel(file.getInputStream(), ArchiveExcelVO.class);
        } catch (IOException e) {
            log.error("读取Excel文件失败", e);
            throw new BusinessException("读取Excel文件失败");
        }

        result.setTotalRows(dataList.size());

        // 逐行处理（rowNum对应Excel行号，表头为第1行，数据从第2行开始）
        int rowNum = 1;
        for (ArchiveExcelVO excelVO : dataList) {
            rowNum++;
            try {
                // 校验必填字段
                if (!StringUtils.hasText(excelVO.getProductModel())) {
                    result.addError(rowNum, "产品型号不能为空");
                    continue;
                }
                if (!StringUtils.hasText(excelVO.getProjectName())) {
                    result.addError(rowNum, "项目名称不能为空");
                    continue;
                }
                if (excelVO.getStandardPrice() == null) {
                    result.addError(rowNum, "标准价格不能为空");
                    continue;
                }

                // 根据分类名称查分类ID
                Integer categoryId = null;
                if (StringUtils.hasText(excelVO.getCategoryName())) {
                    ProductCategory category = productCategoryMapper.selectOne(
                            new LambdaQueryWrapper<ProductCategory>()
                                    .eq(ProductCategory::getCategoryName, excelVO.getCategoryName())
                                    .eq(ProductCategory::getStatus, 1));
                    if (category != null) {
                        categoryId = category.getCategoryId();
                    }
                }

                // 查/创建product
                Product product = findOrCreateProduct(excelVO.getProductModel(),
                        excelVO.getProductName(), categoryId, currentUserId);

                // 查/创建project
                Project project = findOrCreateProject(excelVO.getProjectName(),
                        excelVO.getProjectCode(), excelVO.getProjectLeader(), currentUserId);

                // 检查重复
                Archive existing = archiveMapper.checkDuplicate(product.getProductId(), project.getProjectId());
                if (existing != null) {
                    result.addError(rowNum, "该产品在此项目中已存在档案记录");
                    continue;
                }

                // 创建archive
                Archive archive = new Archive();
                archive.setProductId(product.getProductId());
                archive.setProjectId(project.getProjectId());
                archive.setStandardPrice(excelVO.getStandardPrice());
                archive.setRemarks(excelVO.getRemarks());
                archive.setStatus(1);
                archive.setCreatedBy(currentUserId);
                archive.setCreatedAt(LocalDateTime.now());
                archiveMapper.insert(archive);

                result.setSuccessCount(result.getSuccessCount() + 1);
            } catch (Exception e) {
                log.error("导入第{}行数据失败", rowNum, e);
                result.addError(rowNum, e.getMessage());
            }
        }

        result.setFailureCount(result.getTotalRows() - result.getSuccessCount());

        // 记录IMPORT日志
        operationLogService.recordLog(currentUserId, OperationType.IMPORT.getCode(),
                "ARCHIVE", null,
                "导入档案(总数:" + result.getTotalRows()
                        + ",成功:" + result.getSuccessCount()
                        + ",失败:" + result.getFailureCount() + ")",
                null, null);

        return result;
    }

    /**
     * 导出档案
     */
    @Override
    public void exportArchives(ArchiveQueryDTO queryDTO, List<Long> ids, HttpServletResponse response) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        List<ArchiveVO> archiveList;
        if (!CollectionUtils.isEmpty(ids)) {
            // 按指定ID列表导出
            archiveList = archiveMapper.selectArchiveListByIds(ids);
        } else {
            // 按条件导出全部（不分页，设pageSize大）
            queryDTO.setPageNum(1);
            queryDTO.setPageSize(10000);
            if (queryDTO.getStatus() == null) {
                queryDTO.setStatus(1);
            }
            Page<ArchiveVO> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
            IPage<ArchiveVO> pageResult = archiveMapper.selectArchivePage(page, queryDTO);
            archiveList = pageResult.getRecords();
        }

        // 转换为ArchiveExcelVO列表
        List<ArchiveExcelVO> excelList = new ArrayList<>();
        for (ArchiveVO vo : archiveList) {
            ArchiveExcelVO excel = new ArchiveExcelVO();
            excel.setProductName(vo.getProductName());
            excel.setProductModel(vo.getProductModel());
            excel.setCategoryName(vo.getCategoryName());
            excel.setProjectName(vo.getProjectName());
            excel.setProjectCode(vo.getProjectCode());
            excel.setProjectLeader(vo.getProjectLeader());
            excel.setStandardPrice(vo.getStandardPrice());
            excel.setRemarks(vo.getRemarks());
            excelList.add(excel);
        }

        // 导出Excel
        try {
            excelUtils.exportExcel(response, ArchiveExcelVO.class, excelList, "档案列表", "档案数据");
        } catch (IOException e) {
            log.error("导出Excel失败", e);
            throw new BusinessException("导出Excel失败");
        }

        // 记录EXPORT日志
        operationLogService.recordLog(currentUserId, OperationType.EXPORT.getCode(),
                "ARCHIVE", null, "导出档案(数量:" + excelList.size() + ")",
                null, null);
    }

    /**
     * 下载导入模板
     */
    @Override
    public void downloadTemplate(HttpServletResponse response) {
        try {
            excelUtils.downloadTemplate(response, ArchiveExcelVO.class, "档案导入模板", "档案数据");
        } catch (IOException e) {
            log.error("下载模板失败", e);
            throw new BusinessException("下载模板失败");
        }
    }

    /**
     * 检查重复（同产品型号+同项目）
     */
    @Override
    public boolean checkDuplicate(String productModel, Long projectId, Long archiveId) {
        // 根据productModel查Product
        Product product = productMapper.selectOne(new LambdaQueryWrapper<Product>()
                .eq(Product::getProductModel, productModel)
                .eq(Product::getStatus, 1));
        if (product == null) {
            return false;
        }

        // 检查是否已存在档案记录（排除自身）
        Archive existing = archiveMapper.checkDuplicate(product.getProductId(), projectId);
        if (existing == null) {
            return false;
        }
        // 编辑时排除自身
        if (archiveId != null && existing.getArchiveId().equals(archiveId)) {
            return false;
        }
        return true;
    }

    /**
     * 根据产品ID查询关联档案
     */
    @Override
    public List<ArchiveVO> getArchivesByProductId(Long productId) {
        return archiveMapper.selectByProductId(productId);
    }

    /**
     * 根据项目ID查询关联档案
     */
    @Override
    public List<ArchiveVO> getArchivesByProjectId(Long projectId) {
        return archiveMapper.selectByProjectId(projectId);
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 根据产品型号查找或创建产品
     *
     * @param productModel  产品型号
     * @param productName   产品名称（创建新产品时使用）
     * @param categoryId    分类ID
     * @param currentUserId 当前用户ID
     * @return 产品实体
     */
    private Product findOrCreateProduct(String productModel, String productName,
                                        Integer categoryId, Long currentUserId) {
        Product product = productMapper.selectOne(new LambdaQueryWrapper<Product>()
                .eq(Product::getProductModel, productModel)
                .eq(Product::getStatus, 1));
        if (product == null) {
            product = new Product();
            product.setProductName(productName);
            product.setProductModel(productModel);
            product.setCategoryId(categoryId);
            product.setStatus(1);
            product.setCreatedBy(currentUserId);
            product.setCreatedAt(LocalDateTime.now());
            productMapper.insert(product);
            log.info("导入时自动创建产品: model={}, id={}", productModel, product.getProductId());
        }
        return product;
    }

    /**
     * 根据项目名称查找或创建项目
     *
     * @param projectName   项目名称
     * @param projectCode   项目编码（创建新项目时使用）
     * @param projectLeader 项目负责人（创建新项目时使用）
     * @param currentUserId 当前用户ID
     * @return 项目实体
     */
    private Project findOrCreateProject(String projectName, String projectCode,
                                        String projectLeader, Long currentUserId) {
        Project project = projectMapper.selectOne(new LambdaQueryWrapper<Project>()
                .eq(Project::getProjectName, projectName)
                .eq(Project::getStatus, 1));
        if (project == null) {
            project = new Project();
            project.setProjectName(projectName);
            project.setProjectCode(projectCode);
            project.setProjectLeader(projectLeader);
            project.setStatus(1);
            project.setCreatedBy(currentUserId);
            project.setCreatedAt(LocalDateTime.now());
            projectMapper.insert(project);
            log.info("导入时自动创建项目: name={}, id={}", projectName, project.getProjectId());
        }
        return project;
    }

    /**
     * 对象序列化为JSON字符串
     *
     * @param obj 待序列化对象
     * @return JSON字符串
     */
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("序列化JSON失败", e);
            return null;
        }
    }
}
