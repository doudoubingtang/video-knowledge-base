package com.vkb.user.controller;

import com.vkb.common.util.Result;
import com.vkb.user.dto.LoginRequest;
import com.vkb.user.dto.RegisterRequest;
import com.vkb.user.dto.UserDTO;
import com.vkb.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "认证接口")
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<UserDTO> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(userService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<UserDTO> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新 Token")
    public Result<String> refresh(@RequestParam String refreshToken) {
        return Result.success(userService.refreshToken(refreshToken));
    }

    @GetMapping("/check/{username}")
    @Operation(summary = "检查用户名是否存在")
    public Result<Boolean> checkUsername(@PathVariable String username) {
        return Result.success(userService.checkUsername(username));
    }
}
