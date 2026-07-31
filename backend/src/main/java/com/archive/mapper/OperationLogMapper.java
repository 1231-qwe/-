package com.archive.mapper;

import com.archive.entity.OperationLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 操作日志 Mapper
 *
 * @author archive-system
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {

    /**
     * 分页查询操作日志列表
     *
     * @param page  分页参数
     * @param query 查询条件
     * @return 操作日志分页结果
     */
    IPage<OperationLog> selectLogPage(Page page, @Param("query") Map<String, Object> query);

    /**
     * 查询日志列表（导出用，不分页）
     *
     * @param query 查询条件
     * @return 操作日志列表
     */
    List<OperationLog> selectLogList(@Param("query") Map<String, Object> query);
}
