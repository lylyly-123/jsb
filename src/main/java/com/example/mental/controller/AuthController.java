package com.example.mental.controller;

import com.example.mental.entity.SysUser;
import com.example.mental.service.AuthService;
import com.example.mental.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String root(HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        return redirectByRole(user);
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        try {
            SysUser user = authService.login(username, password);
            session.setAttribute(WebUtil.LOGIN_USER, user);
            session.setAttribute("currentUser", user);
            return redirectByRole(user);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "系统暂不可用，请检查数据库连接和初始化数据");
            return "redirect:/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new SysUser());
        return "register";
    }

    @PostMapping("/register")
    public String register(SysUser user,
                           @RequestParam String password,
                           RedirectAttributes redirectAttributes) {
        try {
            authService.register(user, password);
            redirectAttributes.addFlashAttribute("success", "注册成功，请登录");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "系统暂不可用，请检查数据库连接和初始化数据");
            return "redirect:/register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private String redirectByRole(SysUser user) {
        return switch (user.getRole()) {
            case "ADMIN" -> "redirect:/admin/index";
            case "MEDICAL" -> "redirect:/medical/index";
            case "FAMILY" -> "redirect:/family/index";
            default -> "redirect:/login";
        };
    }
}
