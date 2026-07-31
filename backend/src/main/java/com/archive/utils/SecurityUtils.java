package com.archive.utils;

import com.archive.common.BusinessException;
import com.archive.common.ResultCode;
import com.archive.security.SecurityUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全工具类
 * 从 SecurityContext 获取当前登录用户信息
 *
 * @author archive-system
 */
public class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 获取当前认证信息
     *
     * @return Authentication
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 获取当前登录用户详情
     *
     * @return SecurityUserDetails
     */
    public static SecurityUserDetails getCurrentUserDetails() {
        Authentication authentication = getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof SecurityUserDetails) {
            return (SecurityUserDetails) principal;
        }
        throw new BusinessException(ResultCode.UNAUTHORIZED, "无法获取当前用户信息");
    }

    /**
     * 获取当前登录用户ID
     *
     * @return 用户ID
     */
    public static Long getCurrentUserId() {
        return getCurrentUserDetails().getUserId();
    }

    /**
     * 获取当前登录用户名
     *
     * @return 用户名
     */
    public static String getCurrentUsername() {
        return getCurrentUserDetails().getUsername();
    }

    /**
     * 获取当前登录用户真实姓名
     *
     * @return 真实姓名
     */
    public static String getCurrentRealName() {
        return getCurrentUserDetails().getRealName();
    }

    /**
     * 获取当前登录用户角色编码
     *
     * @return 角色编码
     */
    public static String getCurrentRoleCode() {
        return getCurrentUserDetails().getRoleCode();
    }

    /**
     * 获取当前登录用户角色ID
     *
     * @return 角色ID
     */
    public static Integer getCurrentRoleId() {
        return getCurrentUserDetails().getRoleId();
    }

    /**
     * 获取当前登录用户角色名称
     *
     * @return 角色名称
     */
    public static String getCurrentRoleName() {
        return getCurrentUserDetails().getRoleName();
    }

    /**
     * 判断当前用户是否为管理员
     *
     * @return 是否管理员
     */
    public static boolean isAdmin() {
        return "ADMIN".equals(getCurrentRoleCode());
    }

    /**
     * 判断当前用户是否为市场人员
     *
     * @return 是否市场人员
     */
    public static boolean isMarket() {
        return "MARKET".equals(getCurrentRoleCode());
    }
}
