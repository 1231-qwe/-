package com.archive.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 产品分类新增/修改DTO
 *
 * @author archive-system
 */
@Data
@Schema(description = "产品分类参数")
public class CategoryDTO {

    @Schema(description = "分类ID（修改时必填）")
    private Integer categoryId;

    @NotBlank(message = "分类名称不能为空")
    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @Schema(description = "状态：1-启用，0-禁用")
    private Integer status;
}
