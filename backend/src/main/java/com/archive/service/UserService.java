package com.archive.service;

import com.archive.dto.PasswordDTO;
import com.archive.dto.UserDTO;
import com.archive.dto.UserVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 用户 Service
 *
 * @author archive-system
 */
public interface UserService {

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
    IPage<UserVO> getUserPage(Integer pageNum, Integer pageSize, String keyword, String roleCode, Integer status);

    /**
     * 根据ID查询用户
     *
     * @param userId 用户ID
     * @return 用户视图对象
     */
    UserVO getUserById(Long userId);

    /**
     * 新增用户
     *
     * @param userDTO 用户信息
     */
    void createUser(UserDTO userDTO);

    /**
     * 修改用户
     *
     * @param userDTO 用户信息
     */
    void updateUser(UserDTO userDTO);

    /**
     * 删除用户
     *
     * @param userId 用户ID
     */
    void deleteUser(Long userId);

    /**
     * 修改密码
     *
     * @param userId       用户ID
     * @param passwordDTO 密码信息
     */
    void changePassword(Long userId, PasswordDTO passwordDTO);

    /**
     * 重置密码（管理员操作）
     *
     * @param userId      用户ID
     * @param newPassword 新密码（为空则重置为默认密码）
     */
    void resetPassword(Long userId, String newPassword);
}
