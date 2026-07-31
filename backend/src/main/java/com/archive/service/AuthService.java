package com.archive.service;

import com.archive.dto.LoginDTO;
import com.archive.dto.LoginVO;

/**
 * 认证 Service
 *
 * @author archive-system
 */
public interface AuthService {

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 登录结果（含token）
     */
    LoginVO login(LoginDTO loginDTO);
}
