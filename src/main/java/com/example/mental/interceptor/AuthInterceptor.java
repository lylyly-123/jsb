package com.example.mental.interceptor;

import com.example.mental.entity.SysUser;
import com.example.mental.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        if (isPublic(uri)) {
            return true;
        }
        SysUser user = WebUtil.currentUser(request.getSession());
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (uri.startsWith("/admin") && !"ADMIN".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/error?message=无权访问管理员页面");
            return false;
        }
        if (uri.startsWith("/medical") && !"MEDICAL".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/error?message=无权访问医护人员页面");
            return false;
        }
        if (uri.startsWith("/family") && !"FAMILY".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/error?message=无权访问家属页面");
            return false;
        }
        return true;
    }

    private boolean isPublic(String uri) {
        return uri.equals("/")
                || uri.equals("/login")
                || uri.equals("/register")
                || uri.equals("/logout")
                || uri.startsWith("/css/")
                || uri.startsWith("/js/")
                || uri.startsWith("/webjars/")
                || uri.startsWith("/error");
    }
}
