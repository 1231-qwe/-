package com.archive.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 操作日志查询DTO
 *
 * @author archive-system
 */
@Data
@Schema(description = "操作日志查询参数")
public class OperationLogQueryDTO {

    @Schema(description = "操作用户ID")
    private Long userId;

    @Schema(description = "操作类型：CREATE/UPDATE/DELETE/IMPORT/EXPORT/LOGIN")
    private String operationType;

    @Schema(description = "目标类型")
    private String targetType;

    @Schema(description = "开始日期（yyyy-MM-dd）")
    private String startTime;

    @Schema(description = "结束日期（yyyy-MM-dd）")
    private String endTime;

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页条数", example = "10")
    private Integer pageSize = 10;
}
