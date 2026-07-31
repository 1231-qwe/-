package com.archive.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 项目新增/修改DTO
 *
 * @author archive-system
 */
@Data
@Schema(description = "项目参数")
public class ProjectDTO {

    @Schema(description = "项目ID（修改时必填）")
    private Long projectId;

    @NotBlank(message = "项目名称不能为空")
    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "项目编码")
    private String projectCode;

    @Schema(description = "项目负责人")
    private String projectLeader;

    @Schema(description = "状态：1-启用，0-禁用")
    private Integer status;
}
