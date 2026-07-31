package com.archive.controller;

import com.archive.aspect.Log;
import com.archive.common.OperationType;
import com.archive.common.Result;
import com.archive.dto.PasswordDTO;
import com.archive.dto.UserDTO;
import com.archive.dto.UserVO;
import com.archive.service.UserService;
import com.archive.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 用户 Controller
 *
 * @author archive-system
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "用户管理", description = "用户增删改查及密码管理接口")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 分页查询用户列表
     *
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @param keyword  搜索关键字
     * @return 用户分页结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询用户列表", description = "支持按用户名/真实姓名、角色、状态搜索")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<IPage<UserVO>> getUserPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String roleCode,
            @RequestParam(required = false) Integer status) {
        IPage<UserVO> page = userService.getUserPage(pageNum, pageSize, keyword, roleCode, status);
        return Result.success(page);
    }

    /**
     * 根据ID查询用户
     *
     * @param userId 用户ID
     * @return 用户视图对象
     */
    @GetMapping("/{userId}")
    @Operation(summary = "根据ID查询用户", description = "获取用户详细信息")
    public Result<UserVO> getUserById(@PathVariable Long userId) {
        UserVO userVO = userService.getUserById(userId);
        return Result.success(userVO);
    }

    /**
     * 新增用户
     *
     * @param userDTO 用户信息
     * @return 操作结果
     */
    @PostMapping
    @Operation(summary = "新增用户", description = "管理员新增用户")
    @PreAuthorize("hasRole('ADMIN')")
    @Log(operationType = OperationType.CREATE, targetType = "User", description = "新增用户")
    public Result<Void> createUser(@Valid @RequestBody UserDTO userDTO) {
        userService.createUser(userDTO);
        return Result.success();
    }

    /**
     * 修改用户
     *
     * @param userDTO 用户信息
     * @return 操作结果
     */
    @PutMapping
    @Operation(summary = "修改用户", description = "管理员修改用户信息")
    @PreAuthorize("hasRole('ADMIN')")
    @Log(operationType = OperationType.UPDATE, targetType = "User", description = "修改用户")
    public Result<Void> updateUser(@Valid @RequestBody UserDTO userDTO) {
        userService.updateUser(userDTO);
        return Result.success();
    }

    /**
     * 删除用户
     *
     * @param userId 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{userId}")
    @Operation(summary = "删除用户", description = "管理员删除用户")
    @PreAuthorize("hasRole('ADMIN')")
    @Log(operationType = OperationType.DELETE, targetType = "User", description = "删除用户")
    public Result<Void> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return Result.success();
    }

    /**
     * 修改密码
     *
     * @param passwordDTO 密码信息
     * @return 操作结果
     */
    @PutMapping("/password")
    @Operation(summary = "修改密码", description = "当前登录用户修改自己的密码")
    @Log(operationType = OperationType.UPDATE, targetType = "User", description = "修改密码")
    public Result<Void> changePassword(@Valid @RequestBody PasswordDTO passwordDTO) {
        userService.changePassword(SecurityUtils.getCurrentUserId(), passwordDTO);
        return Result.success();
    }

    /**
     * 重置密码
     *
     * @param userId 用户ID
     * @return 操作结果
     */
    @PutMapping("/{userId}/resetPassword")
    @Operation(summary = "重置密码", description = "管理员重置指定用户密码")
    @PreAuthorize("hasRole('ADMIN')")
    @Log(operationType = OperationType.UPDATE, targetType = "User", description = "重置密码")
    public Result<Void> resetPassword(@PathVariable Long userId, @RequestBody java.util.Map<String, String> body) {
        String newPassword = body != null ? body.get("newPassword") : null;
        userService.resetPassword(userId, newPassword);
        return Result.success();
    }
}
