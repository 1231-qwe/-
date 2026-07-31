package com.archive.service.impl;

import com.archive.dto.OperationLogQueryDTO;
import com.archive.entity.OperationLog;
import com.archive.mapper.OperationLogMapper;
import com.archive.service.OperationLogService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 操作日志 Service 实现
 *
 * @author archive-system
 */
@Slf4j
@Service
public class OperationLogServiceImpl implements OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    /**
     * 记录操作日志
     *
     * @param userId        操作用户ID
     * @param operationType 操作类型
     * @param targetType    目标类型
     * @param targetId      目标ID
     * @param content       操作内容
     * @param oldValue      修改前值
     * @param newValue      修改后值
     */
    @Override
    public void recordLog(Long userId, String operationType, String targetType,
                          Long targetId, String content, String oldValue, String newValue) {
        OperationLog operationLog = new OperationLog();
        operationLog.setUserId(userId);
        operationLog.setOperationType(operationType);
        operationLog.setTargetType(targetType);
        operationLog.setTargetId(targetId);
        operationLog.setOperationContent(content);
        operationLog.setOldValue(oldValue);
        operationLog.setNewValue(newValue);
        operationLog.setCreatedAt(LocalDateTime.now());

        operationLogMapper.insert(operationLog);
        log.info("操作日志记录成功: userId={}, operationType={}, targetType={}, targetId={}",
                userId, operationType, targetType, targetId);
    }

    /**
     * 分页查询操作日志
     *
     * @param queryDTO 查询条件
     * @return 日志分页结果
     */
    @Override
    public IPage<OperationLog> getLogPage(OperationLogQueryDTO queryDTO) {
        Map<String, Object> query = buildQueryMap(queryDTO);

        int pageNum = queryDTO.getPageNum() != null ? queryDTO.getPageNum() : 1;
        int pageSize = queryDTO.getPageSize() != null ? queryDTO.getPageSize() : 10;

        Page<OperationLog> page = new Page<>(pageNum, pageSize);
        return operationLogMapper.selectLogPage(page, query);
    }

    /**
     * 查询日志列表（导出用，不分页）
     *
     * @param queryDTO 查询条件
     * @return 日志列表
     */
    @Override
    public List<OperationLog> getLogList(OperationLogQueryDTO queryDTO) {
        Map<String, Object> query = buildQueryMap(queryDTO);
        return operationLogMapper.selectLogList(query);
    }

    /**
     * 构建查询条件Map
     *
     * @param queryDTO 查询条件DTO
     * @return 查询条件Map
     */
    private Map<String, Object> buildQueryMap(OperationLogQueryDTO queryDTO) {
        Map<String, Object> query = new HashMap<>();

        if (queryDTO.getUserId() != null) {
            query.put("userId", queryDTO.getUserId());
        }
        if (queryDTO.getOperationType() != null && !queryDTO.getOperationType().isEmpty()) {
            query.put("operationType", queryDTO.getOperationType());
        }
        if (queryDTO.getTargetType() != null && !queryDTO.getTargetType().isEmpty()) {
            query.put("targetType", queryDTO.getTargetType());
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        if (queryDTO.getStartTime() != null && !queryDTO.getStartTime().isEmpty()) {
            LocalDateTime startTime = LocalDate.parse(queryDTO.getStartTime(), formatter).atStartOfDay();
            query.put("startTime", startTime);
        }
        if (queryDTO.getEndTime() != null && !queryDTO.getEndTime().isEmpty()) {
            LocalDateTime endTime = LocalDate.parse(queryDTO.getEndTime(), formatter).atTime(23, 59, 59);
            query.put("endTime", endTime);
        }

        return query;
    }
}
