package com.archive.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 角色编码枚举
 *
 * @author archive-system
 */
@Getter
@AllArgsConstructor
public enum RoleCode {

    /**
     * 管理员
     */
    ADMIN("ADMIN", "管理员"),

    /**
     * 市场人员
     */
    MARKET("MARKET", "市场人员"),

    /**
     * 查看人员（只读）
     */
    VIEWER("VIEWER", "查看人员");

    /**
     * 角色编码
     */
    private final String code;

    /**
     * 角色描述
     */
    private final String description;
}
