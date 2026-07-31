package com.archive.service;

import com.archive.dto.CategoryDTO;
import com.archive.entity.ProductCategory;

import java.util.List;

/**
 * 产品分类 Service
 *
 * @author archive-system
 */
public interface CategoryService {

    /**
     * 查询所有有效分类
     *
     * @return 分类列表
     */
    List<ProductCategory> list();

    /**
     * 新增分类
     *
     * @param categoryDTO 分类信息
     */
    void create(CategoryDTO categoryDTO);

    /**
     * 修改分类
     *
     * @param categoryDTO 分类信息
     */
    void update(CategoryDTO categoryDTO);

    /**
     * 删除分类
     *
     * @param categoryId 分类ID
     */
    void delete(Integer categoryId);
}
