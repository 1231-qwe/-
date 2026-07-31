package com.archive.service.impl;

import com.archive.common.BusinessException;
import com.archive.common.OperationType;
import com.archive.dto.LoginDTO;
import com.archive.dto.LoginVO;
import com.archive.entity.SysRole;
import com.archive.entity.SysUser;
import com.archive.mapper.SysRoleMapper;
import com.archive.mapper.SysUserMapper;
import com.archive.security.JwtUtils;
import com.archive.service.AuthService;
import com.archive.service.OperationLogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 认证 Service 实现
 *
 * @author archive-system
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 登录结果（含token）
     */
    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 根据用户名查询用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, loginDTO.getUsername());
        SysUser user = sysUserMapper.selectOne(wrapper);

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 验证用户状态
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 查询角色信息
        SysRole role = sysRoleMapper.selectById(user.getRoleId());
        if (role == null) {
            throw new BusinessException("用户角色信息不存在");
        }

        // 生成Token
        String token = jwtUtils.generateToken(user.getUserId(), user.getUsername(), role.getRoleCode());

        // 组装LoginVO
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(user.getUserId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRealName(user.getRealName());
        loginVO.setRoleId(user.getRoleId());
        loginVO.setRoleCode(role.getRoleCode());
        loginVO.setRoleName(role.getRoleName());

        // 记录登录日志
        operationLogService.recordLog(
                user.getUserId(),
                OperationType.LOGIN.getCode(),
                "USER",
                user.getUserId(),
                "用户登录: " + user.getUsername(),
                null,
                null
        );

        log.info("用户登录成功: userId={}, username={}", user.getUserId(), user.getUsername());

        return loginVO;
    }
}
