package com.archive.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 档案新增/修改DTO
 * <p>
 * 新增时通过 productModel 查找或创建产品，通过 projectName 查找或创建项目
 *
 * @author archive-system
 */
@Data
@Schema(description = "档案参数")
public class ArchiveDTO {

    @Schema(description = "档案ID（修改时必填）")
    private Long archiveId;

    @NotBlank(message = "产品型号不能为空")
    @Schema(description = "产品型号（用于查找或创建产品）")
    private String productModel;

    @Schema(description = "产品名称（创建新产品时必填）")
    private String productName;

    @Schema(description = "产品分类ID")
    private Integer categoryId;

    @NotBlank(message = "项目名称不能为空")
    @Schema(description = "项目名称（用于查找或创建项目）")
    private String projectName;

    @Schema(description = "项目编码（创建新项目时填写）")
    private String projectCode;

    @Schema(description = "项目负责人（创建新项目时填写）")
    private String projectLeader;

    @NotNull(message = "标准价格不能为空")
    @DecimalMin(value = "0", message = "标准价格不能为负数")
    @Schema(description = "标准价格")
    private BigDecimal standardPrice;

    @Schema(description = "备注")
    private String remarks;
}
