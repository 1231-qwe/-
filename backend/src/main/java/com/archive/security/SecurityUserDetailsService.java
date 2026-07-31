package com.archive.security;

import com.archive.entity.SysRole;
import com.archive.entity.SysUser;
import com.archive.mapper.SysRoleMapper;
import com.archive.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security 用户详情服务实现
 * 从数据库加载用户信息
 *
 * @author archive-system
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SecurityUserDetailsService implements UserDetailsService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;

    /**
     * 根据用户名加载用户详情
     *
     * @param username 用户名
     * @return UserDetails
     * @throws UsernameNotFoundException 用户不存在异常
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户信息
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, username);
        SysUser sysUser = sysUserMapper.selectOne(queryWrapper);

        if (sysUser == null) {
            log.warn("用户不存在: {}", username);
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 查询角色信息
        String roleCode = null;
        String roleName = null;
        if (sysUser.getRoleId() != null) {
            SysRole role = sysRoleMapper.selectById(sysUser.getRoleId());
            if (role != null) {
                roleCode = role.getRoleCode();
                roleName = role.getRoleName();
            }
        }

        return new SecurityUserDetails(sysUser, roleCode, roleName);
    }

    /**
     * 根据用户ID加载用户详情
     *
     * @param userId 用户ID
     * @return UserDetails
     * @throws UsernameNotFoundException 用户不存在异常
     */
    public UserDetails loadUserByUserId(Long userId) throws UsernameNotFoundException {
        SysUser sysUser = sysUserMapper.selectById(userId);

        if (sysUser == null) {
            log.warn("用户不存在: userId={}", userId);
            throw new UsernameNotFoundException("用户不存在: " + userId);
        }

        // 查询角色信息
        String roleCode = null;
        String roleName = null;
        if (sysUser.getRoleId() != null) {
            SysRole role = sysRoleMapper.selectById(sysUser.getRoleId());
            if (role != null) {
                roleCode = role.getRoleCode();
                roleName = role.getRoleName();
            }
        }

        return new SecurityUserDetails(sysUser, roleCode, roleName);
    }
}
