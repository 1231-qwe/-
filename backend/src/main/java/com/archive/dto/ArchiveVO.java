package com.archive.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 档案视图对象（包含关联产品、项目、分类信息）
 *
 * @author archive-system
 */
@Data
@Schema(description = "档案视图对象")
public class ArchiveVO {

    @Schema(description = "档案ID")
    private Long archiveId;

    @Schema(description = "产品ID")
    private Long productId;

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "标准价格")
    private BigDecimal standardPrice;

    @Schema(description = "备注")
    private String remarks;

    @Schema(description = "状态：1-启用，0-禁用")
    private Integer status;

    @Schema(description = "创建人ID")
    private Long createdBy;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新人ID")
    private Long updatedBy;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    // ========== 关联字段 ==========

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "产品型号")
    private String productModel;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "项目编码")
    private String projectCode;

    @Schema(description = "项目负责人")
    private String projectLeader;

    @Schema(description = "分类ID")
    private Integer categoryId;

    @Schema(description = "创建人姓名")
    private String creatorName;
}
