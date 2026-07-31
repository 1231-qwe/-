package com.archive.service.impl;

import com.archive.common.BusinessException;
import com.archive.common.OperationType;
import com.archive.dto.ProductDTO;
import com.archive.entity.Archive;
import com.archive.entity.Product;
import com.archive.mapper.ArchiveMapper;
import com.archive.mapper.ProductMapper;
import com.archive.service.OperationLogService;
import com.archive.service.ProductService;
import com.archive.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 产品 Service 实现类
 *
 * @author archive-system
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ArchiveMapper archiveMapper;
    private final OperationLogService operationLogService;
    private final ObjectMapper objectMapper;

    /**
     * 查询所有有效产品
     */
    @Override
    public List<Product> list() {
        return productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getCreatedAt));
    }

    /**
     * 根据ID查询产品
     */
    @Override
    public Product getById(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("产品不存在");
        }
        return product;
    }

    /**
     * 新增产品
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ProductDTO productDTO) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        // 检查productModel唯一
        Long count = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getProductModel, productDTO.getProductModel())
                .eq(Product::getStatus, 1));
        if (count > 0) {
            throw new BusinessException("产品型号已存在");
        }

        Product product = new Product();
        product.setProductName(productDTO.getProductName());
        product.setProductModel(productDTO.getProductModel());
        product.setCategoryId(productDTO.getCategoryId());
        product.setStatus(1);
        product.setCreatedBy(currentUserId);
        product.setCreatedAt(LocalDateTime.now());
        productMapper.insert(product);

        operationLogService.recordLog(currentUserId, OperationType.CREATE.getCode(),
                "PRODUCT", product.getProductId(), "新增产品",
                null, toJson(product));
    }

    /**
     * 修改产品
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ProductDTO productDTO) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        Product product = productMapper.selectById(productDTO.getProductId());
        if (product == null) {
            throw new BusinessException("产品不存在");
        }

        String oldValue = toJson(product);

        // 检查productModel唯一（排除自己）
        Long count = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getProductModel, productDTO.getProductModel())
                .eq(Product::getStatus, 1)
                .ne(Product::getProductId, productDTO.getProductId()));
        if (count > 0) {
            throw new BusinessException("产品型号已存在");
        }

        product.setProductName(productDTO.getProductName());
        product.setProductModel(productDTO.getProductModel());
        product.setCategoryId(productDTO.getCategoryId());
        product.setUpdatedBy(currentUserId);
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(product);

        operationLogService.recordLog(currentUserId, OperationType.UPDATE.getCode(),
                "PRODUCT", product.getProductId(), "修改产品",
                oldValue, toJson(product));
    }

    /**
     * 删除产品（软删除）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long productId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("产品不存在");
        }

        // 检查archive表是否有关联（status=1）
        Long count = archiveMapper.selectCount(new LambdaQueryWrapper<Archive>()
                .eq(Archive::getProductId, productId)
                .eq(Archive::getStatus, 1));
        if (count > 0) {
            throw new BusinessException("该产品存在关联档案，无法删除");
        }

        String oldValue = toJson(product);

        product.setStatus(0);
        product.setUpdatedBy(currentUserId);
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(product);

        operationLogService.recordLog(currentUserId, OperationType.DELETE.getCode(),
                "PRODUCT", productId, "删除产品",
                oldValue, toJson(product));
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
