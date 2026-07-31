package com.archive.controller;

import com.archive.aspect.Log;
import com.archive.common.OperationType;
import com.archive.common.Result;
import com.archive.dto.CategoryDTO;
import com.archive.entity.ProductCategory;
import com.archive.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 产品分类 Controller
 *
 * @author archive-system
 */
@RestController
@RequestMapping("/api/category")
@Tag(name = "产品分类管理", description = "产品分类增删改查接口")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 查询所有有效分类
     *
     * @return 分类列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询分类列表", description = "查询所有有效产品分类")
    public Result<List<ProductCategory>> list() {
        List<ProductCategory> list = categoryService.list();
        return Result.success(list);
    }

    /**
     * 新增分类
     *
     * @param categoryDTO 分类信息
     * @return 操作结果
     */
    @PostMapping
    @Operation(summary = "新增分类", description = "新增一条产品分类")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.CREATE, targetType = "Category", description = "新增分类")
    public Result<Void> create(@Valid @RequestBody CategoryDTO categoryDTO) {
        categoryService.create(categoryDTO);
        return Result.success();
    }

    /**
     * 修改分类
     *
     * @param categoryDTO 分类信息
     * @return 操作结果
     */
    @PutMapping
    @Operation(summary = "修改分类", description = "修改产品分类")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.UPDATE, targetType = "Category", description = "修改分类")
    public Result<Void> update(@Valid @RequestBody CategoryDTO categoryDTO) {
        categoryService.update(categoryDTO);
        return Result.success();
    }

    /**
     * 删除分类
     *
     * @param categoryId 分类ID
     * @return 操作结果
     */
    @DeleteMapping("/{categoryId}")
    @Operation(summary = "删除分类", description = "删除产品分类")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.DELETE, targetType = "Category", description = "删除分类")
    public Result<Void> delete(@PathVariable Integer categoryId) {
        categoryService.delete(categoryId);
        return Result.success();
    }
}
