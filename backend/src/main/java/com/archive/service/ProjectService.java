package com.archive.service;

import com.archive.dto.ProjectDTO;
import com.archive.entity.Project;

import java.util.List;

/**
 * 项目 Service
 *
 * @author archive-system
 */
public interface ProjectService {

    /**
     * 查询所有有效项目
     *
     * @return 项目列表
     */
    List<Project> list();

    /**
     * 根据ID查询项目
     *
     * @param projectId 项目ID
     * @return 项目信息
     */
    Project getById(Long projectId);

    /**
     * 新增项目
     *
     * @param projectDTO 项目信息
     */
    void create(ProjectDTO projectDTO);

    /**
     * 修改项目
     *
     * @param projectDTO 项目信息
     */
    void update(ProjectDTO projectDTO);

    /**
     * 删除项目（软删除）
     *
     * @param projectId 项目ID
     */
    void delete(Long projectId);
}
