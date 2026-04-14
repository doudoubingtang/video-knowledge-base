package com.vkb.user.service;

import com.vkb.user.dto.LoginRequest;
import com.vkb.user.dto.RegisterRequest;
import com.vkb.user.dto.UserDTO;

public interface UserService {

    /**
     * 用户注册
     */
    UserDTO register(RegisterRequest request);

    /**
     * 用户登录
     */
    UserDTO login(LoginRequest request);

    /**
     * 获取用户信息
     */
    UserDTO getUserInfo(Long userId);

    /**
     * 刷新 Token
     */
    String refreshToken(String refreshToken);

    /**
     * 检查用户名是否存在
     */
    boolean checkUsername(String username);
}
