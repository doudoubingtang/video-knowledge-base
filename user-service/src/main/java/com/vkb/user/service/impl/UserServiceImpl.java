package com.vkb.user.service.impl;

import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vkb.common.exception.BizException;
import com.vkb.common.util.JwtUtil;
import com.vkb.user.dto.LoginRequest;
import com.vkb.user.dto.RegisterRequest;
import com.vkb.user.dto.UserDTO;
import com.vkb.user.entity.User;
import com.vkb.user.mapper.UserMapper;
import com.vkb.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String REFRESH_TOKEN_PREFIX = "user:refresh:";
    private static final String ACCESS_TOKEN_PREFIX = "user:access:";

    @Override
    public UserDTO register(RegisterRequest request) {
        // 检查用户名是否存在
        if (checkUsername(request.getUsername())) {
            throw BizException.badRequest("用户名已存在");
        }

        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(SecureUtil.md5(request.getPassword())); // MD5 加密
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(1);

        userMapper.insert(user);
        log.info("用户注册成功: {}", user.getUsername());

        return buildUserDTO(user);
    }

    @Override
    public UserDTO login(LoginRequest request) {
        // 查找用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, request.getUsername())
                        .eq(User::getStatus, 1)
        );

        if (user == null) {
            throw BizException.unauthorized("用户名或密码错误");
        }

        // 验证密码
        String passwordMd5 = SecureUtil.md5(request.getPassword());
        if (!passwordMd5.equals(user.getPassword())) {
            throw BizException.unauthorized("用户名或密码错误");
        }

        log.info("用户登录成功: {}", user.getUsername());
        return buildUserDTO(user);
    }

    @Override
    public UserDTO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        return buildUserDTO(user);
    }

    @Override
    public String refreshToken(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken)) {
            throw BizException.unauthorized("Refresh Token 无效或已过期");
        }

        Long userId = jwtUtil.getUserId(refreshToken);
        String username = jwtUtil.getUsername(refreshToken);

        // 生成新的 Access Token
        return jwtUtil.generateAccessToken(userId, username);
    }

    @Override
    public boolean checkUsername(String username) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
        );
        return count > 0;
    }

    private UserDTO buildUserDTO(User user) {
        // 生成 Token
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

        // 存储到 Redis
        redisTemplate.opsForValue().set(ACCESS_TOKEN_PREFIX + user.getId(), accessToken, 1, TimeUnit.HOURS);
        redisTemplate.opsForValue().set(REFRESH_TOKEN_PREFIX + user.getId(), refreshToken, 7, TimeUnit.DAYS);

        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatarUrl())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
}
