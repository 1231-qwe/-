package com.archive.controller;

import com.archive.aspect.Log;
import com.archive.common.OperationType;
import com.archive.common.Result;
import com.archive.dto.ProductDTO;
import com.archive.entity.Product;
import com.archive.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 产品 Controller
 *
 * @author archive-system
 */
@RestController
@RequestMapping("/api/product")
@Tag(name = "产品管理", description = "产品增删改查接口")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 查询所有有效产品
     *
     * @return 产品列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询产品列表", description = "查询所有有效产品")
    public Result<List<Product>> list() {
        List<Product> list = productService.list();
        return Result.success(list);
    }

    /**
     * 根据ID查询产品
     *
     * @param productId 产品ID
     * @return 产品信息
     */
    @GetMapping("/{productId}")
    @Operation(summary = "根据ID查询产品", description = "获取产品详细信息")
    public Result<Product> getById(@PathVariable Long productId) {
        Product product = productService.getById(productId);
        return Result.success(product);
    }

    /**
     * 新增产品
     *
     * @param productDTO 产品信息
     * @return 操作结果
     */
    @PostMapping
    @Operation(summary = "新增产品", description = "新增一条产品记录")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.CREATE, targetType = "Product", description = "新增产品")
    public Result<Void> create(@Valid @RequestBody ProductDTO productDTO) {
        productService.create(productDTO);
        return Result.success();
    }

    /**
     * 修改产品
     *
     * @param productDTO 产品信息
     * @return 操作结果
     */
    @PutMapping
    @Operation(summary = "修改产品", description = "修改产品记录")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.UPDATE, targetType = "Product", description = "修改产品")
    public Result<Void> update(@Valid @RequestBody ProductDTO productDTO) {
        productService.update(productDTO);
        return Result.success();
    }

    /**
     * 删除产品
     *
     * @param productId 产品ID
     * @return 操作结果
     */
    @DeleteMapping("/{productId}")
    @Operation(summary = "删除产品", description = "软删除产品记录")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.DELETE, targetType = "Product", description = "删除产品")
    public Result<Void> delete(@PathVariable Long productId) {
        productService.delete(productId);
        return Result.success();
    }
}
