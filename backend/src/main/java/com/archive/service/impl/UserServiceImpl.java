package com.archive.service.impl;

import com.archive.common.BusinessException;
import com.archive.dto.PasswordDTO;
import com.archive.dto.UserDTO;
import com.archive.dto.UserVO;
import com.archive.entity.SysRole;
import com.archive.entity.SysUser;
import com.archive.mapper.SysRoleMapper;
import com.archive.mapper.SysUserMapper;
import com.archive.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户 Service 实现
 *
 * @author archive-system
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 默认密码
     */
    private static final String DEFAULT_PASSWORD = "123456";

    /**
     * 分页查询用户列表
     *
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @param keyword  搜索关键字
     * @param roleCode 角色编码（可选）
     * @param status   状态（可选）
     * @return 用户分页结果
     */
    @Override
    public IPage<UserVO> getUserPage(Integer pageNum, Integer pageSize, String keyword, String roleCode, Integer status) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        Page<UserVO> page = new Page<>(pageNum, pageSize);
        return sysUserMapper.selectUserPage(page, keyword, roleCode, status);
    }

    /**
     * 根据ID查询用户
     *
     * @param userId 用户ID
     * @return 用户视图对象
     */
    @Override
    public UserVO getUserById(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        SysRole role = sysRoleMapper.selectById(user.getRoleId());

        UserVO userVO = new UserVO();
        userVO.setUserId(user.getUserId());
        userVO.setUsername(user.getUsername());
        userVO.setRealName(user.getRealName());
        userVO.setRoleId(user.getRoleId());
        userVO.setEmail(user.getEmail());
        userVO.setPhone(user.getPhone());
        userVO.setStatus(user.getStatus());
        userVO.setCreatedAt(user.getCreatedAt());
        userVO.setUpdatedAt(user.getUpdatedAt());
        if (role != null) {
            userVO.setRoleName(role.getRoleName());
            userVO.setRoleCode(role.getRoleCode());
        }
        return userVO;
    }

    /**
     * 新增用户
     *
     * @param userDTO 用户信息
     */
    @Override
    public void createUser(UserDTO userDTO) {
        // 检查用户名唯一
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, userDTO.getUsername());
        Long count = sysUserMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(userDTO.getUsername());
        // 使用传入密码或默认密码123456，BCrypt加密
        String pwd = (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty())
                ? userDTO.getPassword() : DEFAULT_PASSWORD;
        user.setPasswordHash(passwordEncoder.encode(pwd));
        user.setRealName(userDTO.getRealName());
        user.setRoleId(userDTO.getRoleId());
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        user.setStatus(userDTO.getStatus() != null ? userDTO.getStatus() : 1);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        sysUserMapper.insert(user);
        log.info("新增用户成功: username={}", userDTO.getUsername());
    }

    /**
     * 修改用户
     *
     * @param userDTO 用户信息
     */
    @Override
    public void updateUser(UserDTO userDTO) {
        if (userDTO.getUserId() == null) {
            throw new BusinessException("用户ID不能为空");
        }

        SysUser existingUser = sysUserMapper.selectById(userDTO.getUserId());
        if (existingUser == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查用户名唯一（排除自己）
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, userDTO.getUsername());
        wrapper.ne(SysUser::getUserId, userDTO.getUserId());
        Long count = sysUserMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        existingUser.setUsername(userDTO.getUsername());
        existingUser.setRealName(userDTO.getRealName());
        existingUser.setRoleId(userDTO.getRoleId());
        existingUser.setEmail(userDTO.getEmail());
        existingUser.setPhone(userDTO.getPhone());
        existingUser.setStatus(userDTO.getStatus());
        existingUser.setUpdatedAt(LocalDateTime.now());

        sysUserMapper.updateById(existingUser);
        log.info("修改用户成功: userId={}", userDTO.getUserId());
    }

    /**
     * 删除用户（软删除，设置status=0）
     *
     * @param userId 用户ID
     */
    @Override
    public void deleteUser(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 不允许删除admin账号
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("不允许删除管理员账号");
        }

        // 软删除，设置status=0
        user.setStatus(0);
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.updateById(user);
        log.info("删除用户成功（软删除）: userId={}", userId);
    }

    /**
     * 修改密码
     *
     * @param userId      用户ID
     * @param passwordDTO 密码信息
     */
    @Override
    public void changePassword(Long userId, PasswordDTO passwordDTO) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(passwordDTO.getOldPassword(), user.getPasswordHash())) {
            throw new BusinessException("原密码错误");
        }

        // BCrypt加密新密码
        user.setPasswordHash(passwordEncoder.encode(passwordDTO.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.updateById(user);
        log.info("修改密码成功: userId={}", userId);
    }

    /**
     * 重置密码（管理员操作），可指定新密码或重置为默认密码123456
     *
     * @param userId      用户ID
     * @param newPassword 新密码（为空则重置为默认密码）
     */
    @Override
    public void resetPassword(Long userId, String newPassword) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 如果未指定新密码，则重置为默认密码123456
        String passwordToUse = (newPassword != null && !newPassword.isBlank()) ? newPassword : DEFAULT_PASSWORD;
        user.setPasswordHash(passwordEncoder.encode(passwordToUse));
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.updateById(user);
        log.info("重置密码成功: userId={}", userId);
    }
}
