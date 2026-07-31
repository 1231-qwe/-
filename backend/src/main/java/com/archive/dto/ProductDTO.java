package com.archive.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 产品新增/修改DTO
 *
 * @author archive-system
 */
@Data
@Schema(description = "产品参数")
public class ProductDTO {

    @Schema(description = "产品ID（修改时必填）")
    private Long productId;

    @NotBlank(message = "产品名称不能为空")
    @Schema(description = "产品名称")
    private String productName;

    @NotBlank(message = "产品型号不能为空")
    @Schema(description = "产品型号")
    private String productModel;

    @Schema(description = "分类ID")
    private Integer categoryId;

    @Schema(description = "状态：1-启用，0-禁用")
    private Integer status;
}
