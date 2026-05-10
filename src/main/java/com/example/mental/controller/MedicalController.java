package com.example.mental.controller;

import com.example.mental.entity.*;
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
@RequestMapping("/medical")
public class MedicalController {
    private final SysUserService userService;
    private final PatientService patientService;
    private final FollowupPlanService planService;
    private final FollowupRecordService recordService;
    private final RehabilitationEvaluationService evaluationService;
    private final FamilyFeedbackService feedbackService;
    private final StatisticsService statisticsService;

    public MedicalController(SysUserService userService,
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
        model.addAttribute("highRiskPatients", patientService.list(null, "HIGH", null, user));
        return "medical/index";
    }

    @GetMapping("/patients")
    public String patients(@RequestParam(required = false) String name,
                           @RequestParam(required = false) String riskLevel,
                           @RequestParam(required = false) String treatmentStatus,
                           Model model,
                           HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        model.addAttribute("patients", patientService.list(name, riskLevel, treatmentStatus, user));
        model.addAttribute("name", name);
        model.addAttribute("riskLevel", riskLevel);
        model.addAttribute("treatmentStatus", treatmentStatus);
        return "medical/patients";
    }

    @GetMapping("/patients/add")
    public String addPatient(Model model) {
        model.addAttribute("patient", new Patient());
        model.addAttribute("familyUsers", userService.listByRole("FAMILY"));
        return "medical/patient-form";
    }

    @GetMapping("/patients/{id}/edit")
    public String editPatient(@PathVariable Long id, Model model, HttpSession session) {
        model.addAttribute("patient", patientService.findAccessible(id, WebUtil.currentUser(session)));
        model.addAttribute("familyUsers", userService.listByRole("FAMILY"));
        return "medical/patient-form";
    }

    @PostMapping("/patients/save")
    public String savePatient(Patient patient, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            patientService.save(patient, WebUtil.currentUser(session));
            redirectAttributes.addFlashAttribute("success", "患者信息保存成功");
            return "redirect:/medical/patients";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return patient.getId() == null ? "redirect:/medical/patients/add" : "redirect:/medical/patients/" + patient.getId() + "/edit";
        }
    }

    @GetMapping("/patients/{id}")
    public String patientDetail(@PathVariable Long id, Model model, HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        Patient patient = patientService.findAccessible(id, user);
        if (patient == null) {
            return "redirect:/error?message=无权查看该患者";
        }
        model.addAttribute("patient", patient);
        model.addAttribute("plans", planService.list(id, null, user));
        model.addAttribute("records", recordService.list(id, null, null, user));
        model.addAttribute("evaluations", evaluationService.list(id, user));
        model.addAttribute("feedbacks", feedbackService.list(id, user));
        return "medical/patient-detail";
    }

    @GetMapping("/plans")
    public String plans(@RequestParam(required = false) String status, Model model, HttpSession session) {
        model.addAttribute("plans", planService.list(null, status, WebUtil.currentUser(session)));
        model.addAttribute("status", status);
        return "medical/followup-plans";
    }

    @GetMapping("/plans/add")
    public String addPlan(@RequestParam(required = false) Long patientId, Model model, HttpSession session) {
        FollowupPlan plan = new FollowupPlan();
        plan.setPatientId(patientId);
        plan.setPlanDate(LocalDate.now().plusDays(1));
        plan.setStatus("PENDING");
        model.addAttribute("plan", plan);
        model.addAttribute("patients", patientService.list(null, null, null, WebUtil.currentUser(session)));
        return "medical/followup-plan-form";
    }

    @GetMapping("/plans/{id}/edit")
    public String editPlan(@PathVariable Long id, Model model, HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        model.addAttribute("plan", planService.findAccessible(id, user));
        model.addAttribute("patients", patientService.list(null, null, null, user));
        return "medical/followup-plan-form";
    }

    @PostMapping("/plans/save")
    public String savePlan(FollowupPlan plan, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            planService.save(plan, WebUtil.currentUser(session));
            redirectAttributes.addFlashAttribute("success", "随访计划保存成功");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/medical/plans";
    }

    @PostMapping("/plans/{id}/cancel")
    public String cancelPlan(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            planService.cancel(id, WebUtil.currentUser(session));
            redirectAttributes.addFlashAttribute("success", "随访计划已取消");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/medical/plans";
    }

    @GetMapping("/records")
    public String records(@RequestParam(required = false) Long patientId,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                          Model model,
                          HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        model.addAttribute("records", recordService.list(patientId, startDate, endDate, user));
        model.addAttribute("patients", patientService.list(null, null, null, user));
        model.addAttribute("patientId", patientId);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        return "medical/followup-records";
    }

    @GetMapping("/records/add/{planId}")
    public String addRecord(@PathVariable Long planId, Model model, HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        FollowupPlan plan = planService.findAccessible(planId, user);
        if (plan == null) {
            return "redirect:/error?message=无权填写该随访记录";
        }
        FollowupRecord record = new FollowupRecord();
        record.setFollowupDate(LocalDate.now());
        model.addAttribute("plan", plan);
        model.addAttribute("record", record);
        return "medical/followup-record-form";
    }

    @PostMapping("/records/save/{planId}")
    public String saveRecord(@PathVariable Long planId,
                             FollowupRecord record,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            recordService.createFromPlan(record, planId, WebUtil.currentUser(session));
            redirectAttributes.addFlashAttribute("success", "随访记录已保存，计划状态已更新为已完成");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/medical/records";
    }

    @GetMapping("/evaluations")
    public String evaluations(@RequestParam(required = false) Long patientId, Model model, HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        model.addAttribute("evaluations", evaluationService.list(patientId, user));
        model.addAttribute("patients", patientService.list(null, null, null, user));
        model.addAttribute("patientId", patientId);
        return "medical/evaluations";
    }

    @GetMapping("/evaluations/add/{patientId}")
    public String addEvaluation(@PathVariable Long patientId, Model model, HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        Patient patient = patientService.findAccessible(patientId, user);
        if (patient == null) {
            return "redirect:/error?message=无权为该患者填写评估";
        }
        RehabilitationEvaluation evaluation = new RehabilitationEvaluation();
        evaluation.setPatientId(patientId);
        evaluation.setEvaluationDate(LocalDate.now());
        model.addAttribute("patient", patient);
        model.addAttribute("evaluation", evaluation);
        return "medical/evaluation-form";
    }

    @PostMapping("/evaluations/save")
    public String saveEvaluation(RehabilitationEvaluation evaluation,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        try {
            evaluationService.save(evaluation, WebUtil.currentUser(session));
            redirectAttributes.addFlashAttribute("success", "康复评估已保存");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/medical/evaluations";
    }

    @GetMapping("/feedbacks")
    public String feedbacks(@RequestParam(required = false) Long patientId, Model model, HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        model.addAttribute("feedbacks", feedbackService.list(patientId, user));
        model.addAttribute("patients", patientService.list(null, null, null, user));
        model.addAttribute("patientId", patientId);
        return "medical/feedbacks";
    }

    @GetMapping("/statistics")
    public String statistics(Model model, HttpSession session) {
        model.addAttribute("stats", statisticsService.overview(WebUtil.currentUser(session)));
        return "medical/statistics";
    }
}
