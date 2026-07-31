package com.archive.mapper;

import com.archive.dto.ArchiveQueryDTO;
import com.archive.dto.ArchiveVO;
import com.archive.entity.Archive;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 档案 Mapper
 *
 * @author archive-system
 */
@Mapper
public interface ArchiveMapper extends BaseMapper<Archive> {

    /**
     * 分页查询档案列表（关联产品、项目、分类信息）
     *
     * @param page  分页参数
     * @param query 查询条件
     * @return 档案视图对象分页结果
     */
    IPage<ArchiveVO> selectArchivePage(Page page, @Param("query") ArchiveQueryDTO query);

    /**
     * 根据ID查询档案详情（含关联信息）
     *
     * @param archiveId 档案ID
     * @return 档案视图对象
     */
    ArchiveVO selectArchiveDetailById(@Param("archiveId") Long archiveId);

    /**
     * 检查重复（同产品+同项目）
     *
     * @param productId 产品ID
     * @param projectId 项目ID
     * @return 已存在的档案记录
     */
    Archive checkDuplicate(@Param("productId") Long productId, @Param("projectId") Long projectId);

    /**
     * 根据产品ID查询关联档案（双向关联查询）
     *
     * @param productId 产品ID
     * @return 档案列表
     */
    List<ArchiveVO> selectByProductId(@Param("productId") Long productId);

    /**
     * 根据项目ID查询关联档案（双向关联查询）
     *
     * @param projectId 项目ID
     * @return 档案列表
     */
    List<ArchiveVO> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 根据ID列表查询档案（批量导出）
     *
     * @param ids 档案ID列表
     * @return 档案列表
     */
    List<ArchiveVO> selectArchiveListByIds(@Param("ids") List<Long> ids);
}
