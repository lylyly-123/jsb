package com.example.mental.service.impl;

import com.example.mental.entity.SysUser;
import com.example.mental.mapper.FollowupPlanMapper;
import com.example.mental.mapper.FollowupRecordMapper;
import com.example.mental.mapper.PatientMapper;
import com.example.mental.service.StatisticsService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class StatisticsServiceImpl implements StatisticsService {
    private final PatientMapper patientMapper;
    private final FollowupPlanMapper planMapper;
    private final FollowupRecordMapper recordMapper;

    public StatisticsServiceImpl(PatientMapper patientMapper,
                                 FollowupPlanMapper planMapper,
                                 FollowupRecordMapper recordMapper) {
        this.patientMapper = patientMapper;
        this.planMapper = planMapper;
        this.recordMapper = recordMapper;
    }

    @Override
    public Map<String, Object> overview(SysUser currentUser) {
        Long medicalId = "MEDICAL".equals(currentUser.getRole()) ? currentUser.getId() : null;
        LocalDate today = LocalDate.now();
        LocalDate sevenDaysAgo = today.minusDays(6);
        Map<String, Object> stats = new HashMap<>();
        stats.put("patientTotal", patientMapper.countAll(medicalId));
        stats.put("highRiskCount", patientMapper.countHighRisk(medicalId));
        stats.put("pendingPlanCount", planMapper.countPending(medicalId));
        stats.put("completedPlanCount", planMapper.countCompleted(medicalId));
        stats.put("overduePlanCount", planMapper.countOverdue(medicalId, today));
        stats.put("recentRecordCount", recordMapper.countRecent(medicalId, sevenDaysAgo));
        stats.put("riskStats", patientMapper.countByRisk(medicalId));
        stats.put("planStatusStats", planMapper.countByStatus(medicalId, today));
        stats.put("records7Days", recordMapper.countLast7Days(medicalId, sevenDaysAgo));
        return stats;
    }
}
