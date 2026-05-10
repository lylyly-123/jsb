package com.example.mental.service;

import com.example.mental.entity.SysUser;

public interface AuthService {
    SysUser login(String username, String password);

    void register(SysUser user, String rawPassword);
}
