package com.archive.service;

import com.archive.dto.OperationLogQueryDTO;
import com.archive.entity.OperationLog;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 操作日志 Service
 *
 * @author archive-system
 */
public interface OperationLogService {

    /**
     * 记录操作日志
     *
     * @param userId      操作用户ID
     * @param operationType 操作类型
     * @param targetType  目标类型
     * @param targetId    目标ID
     * @param content     操作内容
     * @param oldValue    修改前值
     * @param newValue    修改后值
     */
    void recordLog(Long userId, String operationType, String targetType,
                   Long targetId, String content, String oldValue, String newValue);

    /**
     * 分页查询操作日志
     *
     * @param queryDTO 查询条件
     * @return 日志分页结果
     */
    IPage<OperationLog> getLogPage(OperationLogQueryDTO queryDTO);

    /**
     * 查询日志列表（导出用）
     *
     * @param queryDTO 查询条件
     * @return 日志列表
     */
    List<OperationLog> getLogList(OperationLogQueryDTO queryDTO);
}
