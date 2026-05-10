package com.example.mental.controller;

import com.example.mental.entity.FamilyFeedback;
import com.example.mental.entity.Patient;
import com.example.mental.entity.SysUser;
import com.example.mental.service.FamilyFeedbackService;
import com.example.mental.service.FollowupPlanService;
import com.example.mental.service.FollowupRecordService;
import com.example.mental.service.PatientService;
import com.example.mental.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/family")
public class FamilyController {
    private final PatientService patientService;
    private final FollowupPlanService planService;
    private final FollowupRecordService recordService;
    private final FamilyFeedbackService feedbackService;

    public FamilyController(PatientService patientService,
                            FollowupPlanService planService,
                            FollowupRecordService recordService,
                            FamilyFeedbackService feedbackService) {
        this.patientService = patientService;
        this.planService = planService;
        this.recordService = recordService;
        this.feedbackService = feedbackService;
    }

    @GetMapping("/index")
    public String index(Model model, HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        Patient patient = patientService.findByFamilyUserId(user.getId());
        model.addAttribute("patient", patient);
        model.addAttribute("plans", planService.upcoming(user, 5));
        model.addAttribute("feedbacks", feedbackService.list(null, user));
        return "family/index";
    }

    @GetMapping("/patient")
    public String patient(Model model, HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        Patient patient = patientService.findByFamilyUserId(user.getId());
        model.addAttribute("patient", patient);
        if (patient != null) {
            model.addAttribute("records", recordService.list(patient.getId(), null, null, user));
        }
        return "family/patient";
    }

    @GetMapping("/reminders")
    public String reminders(Model model, HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        model.addAttribute("plans", planService.list(null, null, user));
        return "family/followup-reminders";
    }

    @GetMapping("/feedbacks")
    public String feedbacks(Model model, HttpSession session) {
        model.addAttribute("feedbacks", feedbackService.list(null, WebUtil.currentUser(session)));
        return "family/feedbacks";
    }

    @GetMapping("/feedbacks/add")
    public String addFeedback(Model model, HttpSession session) {
        SysUser user = WebUtil.currentUser(session);
        Patient patient = patientService.findByFamilyUserId(user.getId());
        FamilyFeedback feedback = new FamilyFeedback();
        feedback.setFeedbackDate(LocalDate.now());
        if (patient != null) {
            feedback.setPatientId(patient.getId());
        }
        model.addAttribute("patient", patient);
        model.addAttribute("feedback", feedback);
        return "family/feedback-form";
    }

    @PostMapping("/feedbacks/save")
    public String saveFeedback(FamilyFeedback feedback,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        try {
            feedbackService.save(feedback, WebUtil.currentUser(session));
            redirectAttributes.addFlashAttribute("success", "家属反馈提交成功");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/family/feedbacks";
    }
}
