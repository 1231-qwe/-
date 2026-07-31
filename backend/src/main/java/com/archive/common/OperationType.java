package com.archive.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 操作类型枚举
 *
 * @author archive-system
 */
@Getter
@AllArgsConstructor
public enum OperationType {

    /**
     * 新增
     */
    CREATE("CREATE", "新增"),

    /**
     * 修改
     */
    UPDATE("UPDATE", "修改"),

    /**
     * 删除
     */
    DELETE("DELETE", "删除"),

    /**
     * 导入
     */
    IMPORT("IMPORT", "导入"),

    /**
     * 导出
     */
    EXPORT("EXPORT", "导出"),

    /**
     * 登录
     */
    LOGIN("LOGIN", "登录");

    /**
     * 操作类型编码
     */
    private final String code;

    /**
     * 操作类型描述
     */
    private final String description;
}
