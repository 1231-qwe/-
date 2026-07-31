package com.archive.security;

import com.archive.entity.SysUser;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Spring Security 用户详情包装类
 * 封装 SysUser 实体实现 UserDetails 接口
 *
 * @author archive-system
 */
@Getter
public class SecurityUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L;

    /**
     * 用户实体
     */
    private final SysUser sysUser;

    /**
     * 角色编码
     */
    private final String roleCode;

    /**
     * 角色名称
     */
    private final String roleName;

    public SecurityUserDetails(SysUser sysUser, String roleCode, String roleName) {
        this.sysUser = sysUser;
        this.roleCode = roleCode;
        this.roleName = roleName;
    }

    /**
     * 获取权限集合
     *
     * @return 权限集合
     */
    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (roleCode != null) {
            return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + roleCode));
        }
        return Collections.emptyList();
    }

    /**
     * 获取密码
     *
     * @return 密码哈希值
     */
    @Override
    @JsonIgnore
    public String getPassword() {
        return sysUser.getPasswordHash();
    }

    /**
     * 获取用户名
     *
     * @return 用户名
     */
    @Override
    public String getUsername() {
        return sysUser.getUsername();
    }

    /**
     * 账户是否未过期
     *
     * @return 是否未过期
     */
    @Override
    @JsonIgnore
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * 账户是否未锁定
     *
     * @return 是否未锁定
     */
    @Override
    @JsonIgnore
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * 凭证是否未过期
     *
     * @return 是否未过期
     */
    @Override
    @JsonIgnore
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * 账户是否启用（根据 status 字段判断）
     *
     * @return 是否启用
     */
    @Override
    @JsonIgnore
    public boolean isEnabled() {
        return sysUser.getStatus() != null && sysUser.getStatus() == 1;
    }

    /**
     * 获取用户ID
     *
     * @return 用户ID
     */
    public Long getUserId() {
        return sysUser.getUserId();
    }

    /**
     * 获取真实姓名
     *
     * @return 真实姓名
     */
    public String getRealName() {
        return sysUser.getRealName();
    }

    /**
     * 获取角色ID
     *
     * @return 角色ID
     */
    public Integer getRoleId() {
        return sysUser.getRoleId();
    }

    /**
     * 获取角色名称
     *
     * @return 角色名称
     */
    public String getRoleName() {
        return roleName;
    }
}
