package com.example.mental.service.impl;

import com.example.mental.entity.SysUser;
import com.example.mental.mapper.SysUserMapper;
import com.example.mental.service.SysUserService;
import com.example.mental.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SysUserServiceImpl implements SysUserService {
    private final SysUserMapper userMapper;

    public SysUserServiceImpl(SysUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public SysUser findById(Long id) {
        return userMapper.findById(id);
    }

    @Override
    public List<SysUser> list(String role) {
        return userMapper.findAll(role);
    }

    @Override
    public List<SysUser> listByRole(String role) {
        return userMapper.findByRole(role);
    }

    @Override
    public void save(SysUser user, String rawPassword) {
        if (!StringUtils.hasText(user.getUsername())) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (userMapper.countByUsername(user.getUsername(), user.getId()) > 0) {
            throw new IllegalArgumentException("用户名已存在");
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (StringUtils.hasText(rawPassword)) {
            user.setPasswordHash(PasswordUtil.encode(rawPassword));
        }
        if (user.getId() == null) {
            if (!StringUtils.hasText(rawPassword)) {
                throw new IllegalArgumentException("新增用户必须设置密码");
            }
            userMapper.insert(user);
        } else {
            userMapper.update(user);
        }
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        userMapper.updateStatus(id, status);
    }

    @Override
    public void delete(Long id) {
        if (id != null && id == 1L) {
            throw new IllegalArgumentException("默认管理员账号不允许删除");
        }
        userMapper.deleteById(id);
    }
}
