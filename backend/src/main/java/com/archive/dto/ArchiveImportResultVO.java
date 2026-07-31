package com.archive.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 档案Excel导入结果VO
 *
 * @author archive-system
 */
@Data
@Schema(description = "档案导入结果")
public class ArchiveImportResultVO {

    @Schema(description = "总行数")
    private int totalRows;

    @Schema(description = "成功导入数")
    private int successCount;

    @Schema(description = "失败数")
    private int failureCount;

    @Schema(description = "错误信息列表")
    private List<String> errorMessages = new ArrayList<>();

    /**
     * 添加错误信息
     *
     * @param rowNum 行号
     * @param reason 错误原因
     */
    public void addError(int rowNum, String reason) {
        errorMessages.add("第" + rowNum + "行：" + reason);
    }
}
