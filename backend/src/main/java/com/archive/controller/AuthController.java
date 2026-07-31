package com.archive.controller;

import com.archive.aspect.Log;
import com.archive.common.OperationType;
import com.archive.common.Result;
import com.archive.dto.LoginDTO;
import com.archive.dto.LoginVO;
import com.archive.dto.UserVO;
import com.archive.service.AuthService;
import com.archive.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 认证 Controller
 *
 * @author archive-system
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证管理", description = "用户登录认证相关接口")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 登录结果（含token）
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户名密码登录，返回JWT Token")
    @Log(operationType = OperationType.LOGIN, targetType = "User", description = "用户登录")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = authService.login(loginDTO);
        return Result.success(loginVO);
    }

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息", description = "根据Token获取当前登录用户的详细信息")
    public Result<LoginVO> info() {
        LoginVO vo = new LoginVO();
        vo.setUserId(SecurityUtils.getCurrentUserId());
        vo.setUsername(SecurityUtils.getCurrentUsername());
        vo.setRealName(SecurityUtils.getCurrentRealName());
        vo.setRoleCode(SecurityUtils.getCurrentRoleCode());
        vo.setRoleId(SecurityUtils.getCurrentRoleId());
        vo.setRoleName(SecurityUtils.getCurrentRoleName());
        return Result.success(vo);
    }

    /**
     * 退出登录
     *
     * @param request HTTP请求
     * @return 操作结果
     */
    @PostMapping("/logout")
    @Operation(summary = "退出登录", description = "清除登录状态")
    public Result<Void> logout(HttpServletRequest request) {
        // JWT是无状态的，前端清除Token即可
        // 此接口主要用于记录登出日志
        return Result.success();
    }
}
