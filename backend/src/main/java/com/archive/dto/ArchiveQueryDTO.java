package com.archive.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 档案查询DTO
 *
 * @author archive-system
 */
@Data
@Schema(description = "档案查询参数")
public class ArchiveQueryDTO {

    @Schema(description = "关键字（产品名称/型号/项目名称/编码）")
    private String keyword;

    @Schema(description = "产品分类ID")
    private Integer categoryId;

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "最低价格")
    private BigDecimal minPrice;

    @Schema(description = "最高价格")
    private BigDecimal maxPrice;

    @Schema(description = "开始日期（yyyy-MM-dd）")
    private String startDate;

    @Schema(description = "结束日期（yyyy-MM-dd）")
    private String endDate;

    @Schema(description = "状态：1-启用，0-已删除")
    private Integer status;

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页条数", example = "10")
    private Integer pageSize = 10;
}
