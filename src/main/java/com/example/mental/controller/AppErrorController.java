package com.example.mental.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AppErrorController implements ErrorController {

    @RequestMapping("/error")
    public String error(@RequestParam(required = false) String message, Model model) {
        model.addAttribute("message", message == null ? "页面不存在或无权访问" : message);
        return "error";
    }
}
