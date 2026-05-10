package com.example.mental.entity;

import com.example.mental.util.DictUtil;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SysUser {
    private Long id;
    private String username;
    private String passwordHash;
    private String realName;
    private String role;
    private String phone;
    private String email;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public String getRoleLabel() {
        return DictUtil.label(DictUtil.ROLES, role);
    }

    public String getStatusLabel() {
        return status != null && status == 1 ? "启用" : "禁用";
    }

    public boolean isEnabled() {
        return status != null && status == 1;
    }
}
