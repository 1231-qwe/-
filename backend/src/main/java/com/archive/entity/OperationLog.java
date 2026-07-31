package com.archive.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志表
 *
 * @author archive-system
 */
@Data
@TableName("operation_log")
public class OperationLog {

    /**
     * 日志ID
     */
    @TableId(type = IdType.AUTO)
    private Long logId;

    /**
     * 操作用户ID
     */
    private Long userId;

    /**
     * 操作类型
     */
    private String operationType;

    /**
     * 目标类型
     */
    private String targetType;

    /**
     * 目标ID
     */
    private Long targetId;

    /**
     * 操作内容
     */
    private String operationContent;

    /**
     * 旧值（JSON）
     */
    private String oldValue;

    /**
     * 新值（JSON）
     */
    private String newValue;

    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    // ========== 非数据库字段（关联查询用） ==========

    /**
     * 操作用户名（关联查询）
     */
    @TableField(exist = false)
    private String username;

    /**
     * 操作人真实姓名（关联查询）
     */
    @TableField(exist = false)
    private String realName;
}
