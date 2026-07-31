package com.archive.service.impl;

import com.archive.common.BusinessException;
import com.archive.dto.CategoryDTO;
import com.archive.entity.Product;
import com.archive.entity.ProductCategory;
import com.archive.mapper.ProductCategoryMapper;
import com.archive.mapper.ProductMapper;
import com.archive.service.CategoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 产品分类 Service 实现
 *
 * @author archive-system
 */
@Slf4j
@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private ProductCategoryMapper productCategoryMapper;

    @Autowired
    private ProductMapper productMapper;

    /**
     * 查询所有有效分类
     *
     * @return 分类列表
     */
    @Override
    public List<ProductCategory> list() {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getStatus, 1);
        wrapper.orderByAsc(ProductCategory::getSortOrder);
        return productCategoryMapper.selectList(wrapper);
    }

    /**
     * 新增分类
     *
     * @param categoryDTO 分类信息
     */
    @Override
    public void create(CategoryDTO categoryDTO) {
        // 检查分类名称唯一
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getCategoryName, categoryDTO.getCategoryName());
        Long count = productCategoryMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("分类名称已存在");
        }

        ProductCategory category = new ProductCategory();
        category.setCategoryName(categoryDTO.getCategoryName());
        category.setSortOrder(categoryDTO.getSortOrder() != null ? categoryDTO.getSortOrder() : 0);
        category.setStatus(categoryDTO.getStatus() != null ? categoryDTO.getStatus() : 1);
        category.setCreatedAt(LocalDateTime.now());

        productCategoryMapper.insert(category);
        log.info("新增分类成功: categoryName={}", categoryDTO.getCategoryName());
    }

    /**
     * 修改分类
     *
     * @param categoryDTO 分类信息
     */
    @Override
    public void update(CategoryDTO categoryDTO) {
        if (categoryDTO.getCategoryId() == null) {
            throw new BusinessException("分类ID不能为空");
        }

        ProductCategory existingCategory = productCategoryMapper.selectById(categoryDTO.getCategoryId());
        if (existingCategory == null) {
            throw new BusinessException("分类不存在");
        }

        // 检查分类名称唯一（排除自己）
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getCategoryName, categoryDTO.getCategoryName());
        wrapper.ne(ProductCategory::getCategoryId, categoryDTO.getCategoryId());
        Long count = productCategoryMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("分类名称已存在");
        }

        existingCategory.setCategoryName(categoryDTO.getCategoryName());
        existingCategory.setSortOrder(categoryDTO.getSortOrder());
        existingCategory.setStatus(categoryDTO.getStatus());

        productCategoryMapper.updateById(existingCategory);
        log.info("修改分类成功: categoryId={}", categoryDTO.getCategoryId());
    }

    /**
     * 删除分类（软删除，设置status=0）
     *
     * @param categoryId 分类ID
     */
    @Override
    public void delete(Integer categoryId) {
        ProductCategory category = productCategoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }

        // 检查是否有关联产品（仅统计未删除的产品）
        LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
        productWrapper.eq(Product::getCategoryId, categoryId);
        productWrapper.eq(Product::getStatus, 1);
        Long productCount = productMapper.selectCount(productWrapper);
        if (productCount > 0) {
            throw new BusinessException("该分类下存在关联产品，无法删除");
        }

        // 软删除，设置status=0
        category.setStatus(0);
        productCategoryMapper.updateById(category);
        log.info("删除分类成功（软删除）: categoryId={}", categoryId);
    }
}
