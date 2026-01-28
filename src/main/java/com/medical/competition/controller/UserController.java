package com.medical.competition.controller;

import com.medical.competition.common.Result;
import com.medical.competition.entity.SysUser;
import com.medical.competition.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 用户管理控制器
 */
@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @ApiOperation(value = "获取用户列表", notes = "支持按角色、姓名、电话筛选用户")
    @GetMapping
    public Result<List<SysUser>> getUsers(
            @ApiParam(value = "角色类型") @RequestParam(required = false) String role,
            @ApiParam(value = "用户姓名") @RequestParam(required = false) String name,
            @ApiParam(value = "手机号") @RequestParam(required = false) String phone) {
        return Result.success(userService.getUsers(role, name, phone));
    }

    @ApiOperation(value = "根据ID获取用户详情", notes = "根据用户ID获取用户的详细信息")
    @GetMapping("/{userId}")
    public Result<SysUser> getUserById(
            @ApiParam(value = "用户ID", required = true) @PathVariable Long userId) {
        return Result.success(userService.getById(userId));
    }

    @ApiOperation(value = "创建用户", notes = "创建新用户（需要管理员权限）")
    @PostMapping
    public Result<SysUser> createUser(@Valid @RequestBody SysUser user) {
        return Result.success(userService.createUser(user));
    }

    @ApiOperation(value = "更新用户信息", notes = "更新用户信息（需要管理员权限）")
    @PutMapping("/{userId}")
    public Result<SysUser> updateUser(
            @ApiParam(value = "用户ID", required = true) @PathVariable Long userId,
            @Valid @RequestBody SysUser user) {
        user.setId(userId);
        return Result.success(userService.updateUser(user));
    }

    @ApiOperation(value = "删除用户", notes = "删除指定用户（需要管理员权限）")
    @DeleteMapping("/{userId}")
    public Result<Void> deleteUser(
            @ApiParam(value = "用户ID", required = true) @PathVariable Long userId) {
        userService.removeById(userId);
        return Result.success();
    }

    @ApiOperation(value = "重置用户密码", notes = "重置用户密码为默认密码123456")
    @PostMapping("/{userId}/reset-password")
    public Result<Void> resetPassword(
            @ApiParam(value = "用户ID", required = true) @PathVariable Long userId) {
        userService.resetPassword(userId);
        return Result.success();
    }

    @ApiOperation(value = "更新用户状态", notes = "更新用户的启用/禁用状态")
    @PutMapping("/{userId}/status")
    public Result<Void> updateUserStatus(
            @ApiParam(value = "用户ID", required = true) @PathVariable Long userId,
            @ApiParam(value = "用户状态", required = true) @RequestParam String status) {
        userService.updateUserStatus(userId, status);
        return Result.success();
    }
}