package com.medical.competition.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medical.competition.entity.SysUser;
import com.medical.competition.mapper.SysUserMapper;
import com.medical.competition.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户服务实现
 */
@Service
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserService {

    @Resource
    private PasswordEncoder passwordEncoder;

    @Override
    public List<SysUser> getUsers(String role, String name, String phone) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(role)) {
            wrapper.eq(SysUser::getRole, role);
        }
        if (StringUtils.hasText(name)) {
            wrapper.like(SysUser::getName, name);
        }
        if (StringUtils.hasText(phone)) {
            wrapper.like(SysUser::getPhone, phone);
        }

        wrapper.orderByDesc(SysUser::getCreateTime);

        return list(wrapper);
    }

    @Override
    public SysUser createUser(SysUser user) {
        // 加密密码
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            // 默认密码123456
            user.setPassword(passwordEncoder.encode("123456"));
        }

        // 默认状态为启用
        if (user.getStatus() == null) {
            user.setStatus(1);
        }

        save(user);
        return user;
    }

    @Override
    public SysUser updateUser(SysUser user) {
        // 如果更新密码，需要加密
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            // 不更新密码字段
            user.setPassword(null);
        }

        updateById(user);
        return user;
    }

    @Override
    public void resetPassword(Long userId) {
        SysUser user = getById(userId);
        if (user != null) {
            user.setPassword(passwordEncoder.encode("123456"));
            updateById(user);
        }
    }

    @Override
    public void updateUserStatus(Long userId, String status) {
        SysUser user = getById(userId);
        if (user != null) {
            user.setStatus(Integer.parseInt(status));
            updateById(user);
        }
    }
}
