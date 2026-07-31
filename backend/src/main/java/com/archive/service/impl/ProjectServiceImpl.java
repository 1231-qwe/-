package com.archive.service.impl;

import com.archive.common.BusinessException;
import com.archive.common.OperationType;
import com.archive.dto.ProjectDTO;
import com.archive.entity.Archive;
import com.archive.entity.Project;
import com.archive.mapper.ArchiveMapper;
import com.archive.mapper.ProjectMapper;
import com.archive.service.OperationLogService;
import com.archive.service.ProjectService;
import com.archive.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 项目 Service 实现类
 *
 * @author archive-system
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectMapper projectMapper;
    private final ArchiveMapper archiveMapper;
    private final OperationLogService operationLogService;
    private final ObjectMapper objectMapper;

    /**
     * 查询所有有效项目
     */
    @Override
    public List<Project> list() {
        return projectMapper.selectList(new LambdaQueryWrapper<Project>()
                .eq(Project::getStatus, 1)
                .orderByDesc(Project::getCreatedAt));
    }

    /**
     * 根据ID查询项目
     */
    @Override
    public Project getById(Long projectId) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        return project;
    }

    /**
     * 新增项目
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ProjectDTO projectDTO) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        Project project = new Project();
        project.setProjectName(projectDTO.getProjectName());
        project.setProjectCode(projectDTO.getProjectCode());
        project.setProjectLeader(projectDTO.getProjectLeader());
        project.setStatus(1);
        project.setCreatedBy(currentUserId);
        project.setCreatedAt(LocalDateTime.now());
        projectMapper.insert(project);

        operationLogService.recordLog(currentUserId, OperationType.CREATE.getCode(),
                "PROJECT", project.getProjectId(), "新增项目",
                null, toJson(project));
    }

    /**
     * 修改项目
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ProjectDTO projectDTO) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        Project project = projectMapper.selectById(projectDTO.getProjectId());
        if (project == null) {
            throw new BusinessException("项目不存在");
        }

        String oldValue = toJson(project);

        project.setProjectName(projectDTO.getProjectName());
        project.setProjectCode(projectDTO.getProjectCode());
        project.setProjectLeader(projectDTO.getProjectLeader());
        project.setUpdatedBy(currentUserId);
        project.setUpdatedAt(LocalDateTime.now());
        projectMapper.updateById(project);

        operationLogService.recordLog(currentUserId, OperationType.UPDATE.getCode(),
                "PROJECT", project.getProjectId(), "修改项目",
                oldValue, toJson(project));
    }

    /**
     * 删除项目（软删除）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long projectId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }

        // 检查archive表是否有关联（status=1）
        Long count = archiveMapper.selectCount(new LambdaQueryWrapper<Archive>()
                .eq(Archive::getProjectId, projectId)
                .eq(Archive::getStatus, 1));
        if (count > 0) {
            throw new BusinessException("该项目存在关联档案，无法删除");
        }

        String oldValue = toJson(project);

        project.setStatus(0);
        project.setUpdatedBy(currentUserId);
        project.setUpdatedAt(LocalDateTime.now());
        projectMapper.updateById(project);

        operationLogService.recordLog(currentUserId, OperationType.DELETE.getCode(),
                "PROJECT", projectId, "删除项目",
                oldValue, toJson(project));
    }

    /**
     * 对象序列化为JSON字符串
     *
     * @param obj 待序列化对象
     * @return JSON字符串
     */
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("序列化JSON失败", e);
            return null;
        }
    }
}
