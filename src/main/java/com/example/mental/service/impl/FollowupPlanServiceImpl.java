package com.example.mental.service.impl;

import com.example.mental.entity.FollowupPlan;
import com.example.mental.entity.Patient;
import com.example.mental.entity.SysUser;
import com.example.mental.mapper.FollowupPlanMapper;
import com.example.mental.service.FollowupPlanService;
import com.example.mental.service.PatientService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FollowupPlanServiceImpl implements FollowupPlanService {
    private final FollowupPlanMapper planMapper;
    private final PatientService patientService;

    public FollowupPlanServiceImpl(FollowupPlanMapper planMapper, PatientService patientService) {
        this.planMapper = planMapper;
        this.patientService = patientService;
    }

    @Override
    public FollowupPlan findById(Long id) {
        return planMapper.findById(id);
    }

    @Override
    public FollowupPlan findAccessible(Long id, SysUser currentUser) {
        if ("ADMIN".equals(currentUser.getRole())) {
            return planMapper.findById(id);
        }
        if ("MEDICAL".equals(currentUser.getRole())) {
            return planMapper.findAccessibleById(id, currentUser.getId(), null);
        }
        return planMapper.findAccessibleById(id, null, currentUser.getId());
    }

    @Override
    public List<FollowupPlan> list(Long patientId, String status, SysUser currentUser) {
        Long medicalId = "MEDICAL".equals(currentUser.getRole()) ? currentUser.getId() : null;
        Long familyUserId = "FAMILY".equals(currentUser.getRole()) ? currentUser.getId() : null;
        if ("OVERDUE".equals(status)) {
            return planMapper.findAll(patientId, medicalId, familyUserId, null)
                    .stream()
                    .filter(FollowupPlan::isOverdue)
                    .toList();
        }
        return planMapper.findAll(patientId, medicalId, familyUserId, status);
    }

    @Override
    public List<FollowupPlan> upcoming(SysUser currentUser, int limit) {
        Long medicalId = "MEDICAL".equals(currentUser.getRole()) ? currentUser.getId() : null;
        Long familyUserId = "FAMILY".equals(currentUser.getRole()) ? currentUser.getId() : null;
        return planMapper.findUpcoming(medicalId, familyUserId, limit);
    }

    @Override
    public void save(FollowupPlan plan, SysUser currentUser) {
        if (!"MEDICAL".equals(currentUser.getRole())) {
            throw new IllegalArgumentException("只有医护人员可以维护随访计划");
        }
        Patient patient = patientService.findAccessible(plan.getPatientId(), currentUser);
        if (patient == null) {
            throw new IllegalArgumentException("无权为该患者创建随访计划");
        }
        plan.setMedicalId(currentUser.getId());
        if (plan.getStatus() == null || plan.getStatus().isBlank()) {
            plan.setStatus("PENDING");
        }
        if (plan.getId() == null) {
            planMapper.insert(plan);
        } else {
            FollowupPlan old = findAccessible(plan.getId(), currentUser);
            if (old == null) {
                throw new IllegalArgumentException("无权编辑该计划");
            }
            planMapper.update(plan);
        }
    }

    @Override
    public void cancel(Long id, SysUser currentUser) {
        FollowupPlan old = findAccessible(id, currentUser);
        if (old == null) {
            throw new IllegalArgumentException("无权取消该计划");
        }
        planMapper.updateStatus(id, "CANCELLED");
    }
}
