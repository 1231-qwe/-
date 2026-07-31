package com.archive.controller;

import com.archive.aspect.Log;
import com.archive.common.OperationType;
import com.archive.common.Result;
import com.archive.dto.ProjectDTO;
import com.archive.entity.Project;
import com.archive.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目 Controller
 *
 * @author archive-system
 */
@RestController
@RequestMapping("/api/project")
@Tag(name = "项目管理", description = "项目增删改查接口")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    /**
     * 查询所有有效项目
     *
     * @return 项目列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询项目列表", description = "查询所有有效项目")
    public Result<List<Project>> list() {
        List<Project> list = projectService.list();
        return Result.success(list);
    }

    /**
     * 根据ID查询项目
     *
     * @param projectId 项目ID
     * @return 项目信息
     */
    @GetMapping("/{projectId}")
    @Operation(summary = "根据ID查询项目", description = "获取项目详细信息")
    public Result<Project> getById(@PathVariable Long projectId) {
        Project project = projectService.getById(projectId);
        return Result.success(project);
    }

    /**
     * 新增项目
     *
     * @param projectDTO 项目信息
     * @return 操作结果
     */
    @PostMapping
    @Operation(summary = "新增项目", description = "新增一条项目记录")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.CREATE, targetType = "Project", description = "新增项目")
    public Result<Void> create(@Valid @RequestBody ProjectDTO projectDTO) {
        projectService.create(projectDTO);
        return Result.success();
    }

    /**
     * 修改项目
     *
     * @param projectDTO 项目信息
     * @return 操作结果
     */
    @PutMapping
    @Operation(summary = "修改项目", description = "修改项目记录")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.UPDATE, targetType = "Project", description = "修改项目")
    public Result<Void> update(@Valid @RequestBody ProjectDTO projectDTO) {
        projectService.update(projectDTO);
        return Result.success();
    }

    /**
     * 删除项目
     *
     * @param projectId 项目ID
     * @return 操作结果
     */
    @DeleteMapping("/{projectId}")
    @Operation(summary = "删除项目", description = "软删除项目记录")
    @PreAuthorize("hasAnyRole('ADMIN','MARKET')")
    @Log(operationType = OperationType.DELETE, targetType = "Project", description = "删除项目")
    public Result<Void> delete(@PathVariable Long projectId) {
        projectService.delete(projectId);
        return Result.success();
    }
}
