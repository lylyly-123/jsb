package com.example.mental.service.impl;

import com.example.mental.entity.Patient;
import com.example.mental.entity.RehabilitationEvaluation;
import com.example.mental.entity.SysUser;
import com.example.mental.mapper.RehabilitationEvaluationMapper;
import com.example.mental.service.PatientService;
import com.example.mental.service.RehabilitationEvaluationService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class RehabilitationEvaluationServiceImpl implements RehabilitationEvaluationService {
    private final RehabilitationEvaluationMapper evaluationMapper;
    private final PatientService patientService;

    public RehabilitationEvaluationServiceImpl(RehabilitationEvaluationMapper evaluationMapper, PatientService patientService) {
        this.evaluationMapper = evaluationMapper;
        this.patientService = patientService;
    }

    @Override
    public List<RehabilitationEvaluation> list(Long patientId, SysUser currentUser) {
        Long medicalId = "MEDICAL".equals(currentUser.getRole()) ? currentUser.getId() : null;
        return evaluationMapper.findAll(patientId, medicalId);
    }

    @Override
    public void save(RehabilitationEvaluation evaluation, SysUser currentUser) {
        if (!"MEDICAL".equals(currentUser.getRole())) {
            throw new IllegalArgumentException("只有医护人员可以填写康复评估");
        }
        Patient patient = patientService.findAccessible(evaluation.getPatientId(), currentUser);
        if (patient == null) {
            throw new IllegalArgumentException("无权为该患者填写评估");
        }
        evaluation.setMedicalId(currentUser.getId());
        if (evaluation.getEvaluationDate() == null) {
            evaluation.setEvaluationDate(LocalDate.now());
        }
        int total = score(evaluation.getSelfCareScore())
                + score(evaluation.getSocialFunctionScore())
                + score(evaluation.getMedicationComplianceScore())
                + score(evaluation.getEmotionalStabilityScore());
        evaluation.setTotalScore(total);
        evaluation.setEvaluationLevel(level(total));
        evaluationMapper.insert(evaluation);
    }

    private int score(Integer value) {
        int score = value == null ? 0 : value;
        if (score < 0 || score > 25) {
            throw new IllegalArgumentException("每项评分范围为 0-25 分");
        }
        return score;
    }

    private String level(int total) {
        if (total <= 39) {
            return "较差";
        }
        if (total <= 69) {
            return "一般";
        }
        if (total <= 89) {
            return "良好";
        }
        return "优秀";
    }
}
