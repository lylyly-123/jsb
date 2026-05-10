package com.example.mental.service;

import com.example.mental.entity.SysUser;

import java.util.List;

public interface SysUserService {
    SysUser findById(Long id);

    List<SysUser> list(String role);

    List<SysUser> listByRole(String role);

    void save(SysUser user, String rawPassword);

    void updateStatus(Long id, Integer status);

    void delete(Long id);
}
