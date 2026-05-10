package com.example.mental.util;

import com.example.mental.entity.SysUser;
import jakarta.servlet.http.HttpSession;

public final class WebUtil {
    public static final String LOGIN_USER = "LOGIN_USER";

    private WebUtil() {
    }

    public static SysUser currentUser(HttpSession session) {
        Object user = session.getAttribute(LOGIN_USER);
        return user instanceof SysUser ? (SysUser) user : null;
    }

    public static Long currentUserId(HttpSession session) {
        SysUser user = currentUser(session);
        return user == null ? null : user.getId();
    }
}
