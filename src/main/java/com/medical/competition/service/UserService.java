package com.medical.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.medical.competition.entity.SysUser;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService extends IService<SysUser> {
    
    /**
     * 获取用户列表
     */
    List<SysUser> getUsers(String role, String name, String phone);
    
    /**
     * 创建用户
     */
    SysUser createUser(SysUser user);
    
    /**
     * 更新用户
     */
    SysUser updateUser(SysUser user);
    
    /**
     * 重置密码
     */
    void resetPassword(Long userId);
    
    /**
     * 更新用户状态
     */
    void updateUserStatus(Long userId, String status);
}