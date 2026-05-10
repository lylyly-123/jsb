package com.example.mental.controller;

import com.example.mental.entity.Patient;
import com.example.mental.entity.SysUser;
import com.example.mental.service.*;
import com.example.mental.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final SysUserService userService;
    private final PatientService patientService;
    private final FollowupPlanService planService;
    private final FollowupRecordService recordService;
    private final RehabilitationEvaluationService evaluationService;
    private final FamilyFeedbackService feedbackService;
    private final StatisticsService statisticsService;

    public AdminController(SysUserService userService,
                           PatientService patientService,
                           FollowupPlanService planService,
                           FollowupRecordService recordService,
                           RehabilitationEvaluationService evaluationService,
                           FamilyFeedbackService feedbackService,
                           StatisticsService statisticsService) {
        this.userService = userService;
        this.patientService = patientService;
        this.planService = planService;
        this.recordService = recordService;
        this.evaluationService = evaluationService;
        this.feedbackService = feedbackService;
        this.statisticsService = statisticsService;
    }

    @GetMapping("/index")
    public String index(Model model, HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        model.addAttribute("stats", statisticsService.overview(user));
        model.addAttribute("plans", planService.upcoming(user, 6));
        return "admin/index";
    }

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String role,
                        @RequestParam(required = false) Long editId,
                        Model model) {
        model.addAttribute("users", userService.list(role));
        model.addAttribute("queryRole", role);
        model.addAttribute("editUser", editId == null ? new SysUser() : userService.findById(editId));
        return "admin/users";
    }

    @PostMapping("/users/save")
    public String saveUser(SysUser user,
                           @RequestParam(required = false) String password,
                           RedirectAttributes redirectAttributes) {
        try {
            userService.save(user, password);
            redirectAttributes.addFlashAttribute("success", "用户保存成功");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/status")
    public String userStatus(@PathVariable Long id,
                             @RequestParam Integer status,
                             RedirectAttributes redirectAttributes) {
        userService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "用户状态已更新");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.delete(id);
            redirectAttributes.addFlashAttribute("success", "用户已删除");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "删除失败：" + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/patients")
    public String patients(@RequestParam(required = false) String name,
                           @RequestParam(required = false) String riskLevel,
                           @RequestParam(required = false) String treatmentStatus,
                           @RequestParam(required = false) Long editId,
                           Model model,
                           HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        model.addAttribute("patients", patientService.list(name, riskLevel, treatmentStatus, user));
        model.addAttribute("medicalUsers", userService.listByRole("MEDICAL"));
        model.addAttribute("familyUsers", userService.listByRole("FAMILY"));
        model.addAttribute("editPatient", editId == null ? new Patient() : patientService.findById(editId));
        model.addAttribute("name", name);
        model.addAttribute("riskLevel", riskLevel);
        model.addAttribute("treatmentStatus", treatmentStatus);
        return "admin/patients";
    }

    @PostMapping("/patients/save")
    public String savePatient(Patient patient, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            patientService.save(patient, WebUtil.currentUser(session));
            redirectAttributes.addFlashAttribute("success", "患者信息保存成功");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/patients";
    }

    @PostMapping("/patients/{id}/delete")
    public String deletePatient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            patientService.delete(id);
            redirectAttributes.addFlashAttribute("success", "患者已删除");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/patients";
    }

    @GetMapping("/plans")
    public String plans(@RequestParam(required = false) String status, Model model, HttpSession session) {
        model.addAttribute("plans", planService.list(null, status, WebUtil.currentUser(session)));
        model.addAttribute("status", status);
        return "admin/followup-plans";
    }

    @PostMapping("/plans/{id}/cancel")
    public String cancelPlan(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            planService.cancel(id, WebUtil.currentUser(session));
            redirectAttributes.addFlashAttribute("success", "随访计划已取消");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/plans";
    }

    @GetMapping("/records")
    public String records(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                          Model model,
                          HttpSession session) {
        model.addAttribute("records", recordService.list(null, startDate, endDate, WebUtil.currentUser(session)));
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        return "admin/followup-records";
    }

    @GetMapping("/evaluations")
    public String evaluations(Model model, HttpSession session) {
        model.addAttribute("evaluations", evaluationService.list(null, WebUtil.currentUser(session)));
        return "admin/evaluations";
    }

    @GetMapping("/feedbacks")
    public String feedbacks(Model model, HttpSession session) {
        model.addAttribute("feedbacks", feedbackService.list(null, WebUtil.currentUser(session)));
        return "admin/feedbacks";
    }

    @GetMapping("/statistics")
    public String statistics(Model model, HttpSession session) {
        model.addAttribute("stats", statisticsService.overview(WebUtil.currentUser(session)));
        return "admin/statistics";
    }
}
