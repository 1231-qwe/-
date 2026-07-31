package com.archive.controller;

import com.archive.aspect.Log;
import com.archive.common.OperationType;
import com.archive.common.Result;
import com.archive.dto.OperationLogQueryDTO;
import com.archive.entity.OperationLog;
import com.archive.service.OperationLogService;
import com.archive.utils.ExcelUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

/**
 * 操作日志 Controller
 *
 * @author archive-system
 */
@RestController
@RequestMapping("/api/log")
@Tag(name = "操作日志管理", description = "操作日志查询与导出接口")
@PreAuthorize("hasRole('ADMIN')")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private ExcelUtils excelUtils;

    /**
     * 分页查询操作日志
     *
     * @param queryDTO 查询条件
     * @return 日志分页结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询操作日志", description = "支持按用户、操作类型、目标类型、时间范围查询")
    public Result<IPage<OperationLog>> getLogPage(OperationLogQueryDTO queryDTO) {
        IPage<OperationLog> page = operationLogService.getLogPage(queryDTO);
        return Result.success(page);
    }

    /**
     * 导出操作日志
     *
     * @param queryDTO 查询条件
     * @param response HTTP响应
     * @throws IOException IO异常
     */
    @GetMapping("/export")
    @Operation(summary = "导出操作日志", description = "按条件导出操作日志Excel")
    @Log(operationType = OperationType.EXPORT, targetType = "OperationLog", description = "导出操作日志")
    public void exportLog(OperationLogQueryDTO queryDTO, HttpServletResponse response) throws IOException {
        List<OperationLog> list = operationLogService.getLogList(queryDTO);
        excelUtils.exportExcel(response, OperationLog.class, list, "操作日志", "操作日志");
    }
}
