package com.archive.service;

import com.archive.dto.ProductDTO;
import com.archive.entity.Product;

import java.util.List;

/**
 * 产品 Service
 *
 * @author archive-system
 */
public interface ProductService {

    /**
     * 查询所有有效产品
     *
     * @return 产品列表
     */
    List<Product> list();

    /**
     * 根据ID查询产品
     *
     * @param productId 产品ID
     * @return 产品信息
     */
    Product getById(Long productId);

    /**
     * 新增产品
     *
     * @param productDTO 产品信息
     */
    void create(ProductDTO productDTO);

    /**
     * 修改产品
     *
     * @param productDTO 产品信息
     */
    void update(ProductDTO productDTO);

    /**
     * 删除产品（软删除）
     *
     * @param productId 产品ID
     */
    void delete(Long productId);
}
