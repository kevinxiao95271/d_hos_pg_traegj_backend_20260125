package com.medical.competition.service;

import com.medical.competition.dto.LoginRequest;
import com.medical.competition.entity.SysUser;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 用户登录
     */
    String login(LoginRequest request);
    
    /**
     * 获取当前用户信息
     */
    SysUser getCurrentUser();
    
    /**
     * 根据token获取用户信息
     */
    SysUser getUserByToken(String token);
}