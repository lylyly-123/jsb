package com.example.mental.service.impl;

import com.example.mental.entity.FamilyFeedback;
import com.example.mental.entity.Patient;
import com.example.mental.entity.SysUser;
import com.example.mental.mapper.FamilyFeedbackMapper;
import com.example.mental.service.FamilyFeedbackService;
import com.example.mental.service.PatientService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class FamilyFeedbackServiceImpl implements FamilyFeedbackService {
    private final FamilyFeedbackMapper feedbackMapper;
    private final PatientService patientService;

    public FamilyFeedbackServiceImpl(FamilyFeedbackMapper feedbackMapper, PatientService patientService) {
        this.feedbackMapper = feedbackMapper;
        this.patientService = patientService;
    }

    @Override
    public List<FamilyFeedback> list(Long patientId, SysUser currentUser) {
        Long medicalId = "MEDICAL".equals(currentUser.getRole()) ? currentUser.getId() : null;
        Long familyUserId = "FAMILY".equals(currentUser.getRole()) ? currentUser.getId() : null;
        return feedbackMapper.findAll(patientId, medicalId, familyUserId);
    }

    @Override
    public void save(FamilyFeedback feedback, SysUser currentUser) {
        if (!"FAMILY".equals(currentUser.getRole())) {
            throw new IllegalArgumentException("只有家属可以提交反馈");
        }
        Patient patient = patientService.findAccessible(feedback.getPatientId(), currentUser);
        if (patient == null) {
            throw new IllegalArgumentException("无权为该患者提交反馈");
        }
        feedback.setFamilyUserId(currentUser.getId());
        if (feedback.getFeedbackDate() == null) {
            feedback.setFeedbackDate(LocalDate.now());
        }
        feedbackMapper.insert(feedback);
    }
}
