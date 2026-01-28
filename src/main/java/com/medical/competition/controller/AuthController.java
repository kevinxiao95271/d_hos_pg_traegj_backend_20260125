package com.medical.competition.controller;

import com.medical.competition.common.Result;
import com.medical.competition.dto.LoginRequest;
import com.medical.competition.service.AuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@Api(tags = "认证管理")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @ApiOperation(value = "用户登录", notes = "通过手机号和密码登录，返回JWT Token")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("tokenType", "Bearer");

        return Result.success(data);
    }

    @ApiOperation(value = "获取当前用户信息", notes = "根据Token获取当前登录用户的详细信息")
    @GetMapping("/me")
    public Result<?> getCurrentUser() {
        return Result.success(authService.getCurrentUser());
    }
}