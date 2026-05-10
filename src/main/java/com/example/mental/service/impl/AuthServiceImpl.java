package com.example.mental.service.impl;

import com.example.mental.entity.SysUser;
import com.example.mental.mapper.SysUserMapper;
import com.example.mental.service.AuthService;
import com.example.mental.util.PasswordUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    private final SysUserMapper userMapper;

    public AuthServiceImpl(SysUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public SysUser login(String username, String password) {
        SysUser user = userMapper.findByUsername(username);
        if (user == null || !PasswordUtil.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        if (!user.isEnabled()) {
            throw new IllegalArgumentException("账号已被禁用，请联系管理员");
        }
        user.setPasswordHash(null);
        return user;
    }

    @Override
    public void register(SysUser user, String rawPassword) {
        if (userMapper.countByUsername(user.getUsername(), null) > 0) {
            throw new IllegalArgumentException("用户名已存在");
        }
        if (!"MEDICAL".equals(user.getRole()) && !"FAMILY".equals(user.getRole())) {
            user.setRole("FAMILY");
        }
        user.setPasswordHash(PasswordUtil.encode(rawPassword));
        user.setStatus(1);
        userMapper.insert(user);
    }
}
