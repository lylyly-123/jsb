package com.example.mental.service.impl;

import com.example.mental.entity.FollowupPlan;
import com.example.mental.entity.FollowupRecord;
import com.example.mental.entity.SysUser;
import com.example.mental.mapper.FollowupPlanMapper;
import com.example.mental.mapper.FollowupRecordMapper;
import com.example.mental.service.FollowupPlanService;
import com.example.mental.service.FollowupRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class FollowupRecordServiceImpl implements FollowupRecordService {
    private final FollowupRecordMapper recordMapper;
    private final FollowupPlanMapper planMapper;
    private final FollowupPlanService planService;

    public FollowupRecordServiceImpl(FollowupRecordMapper recordMapper,
                                     FollowupPlanMapper planMapper,
                                     FollowupPlanService planService) {
        this.recordMapper = recordMapper;
        this.planMapper = planMapper;
        this.planService = planService;
    }

    @Override
    public FollowupRecord findByPlanId(Long planId) {
        return recordMapper.findByPlanId(planId);
    }

    @Override
    public List<FollowupRecord> list(Long patientId, LocalDate startDate, LocalDate endDate, SysUser currentUser) {
        Long medicalId = "MEDICAL".equals(currentUser.getRole()) ? currentUser.getId() : null;
        Long familyUserId = "FAMILY".equals(currentUser.getRole()) ? currentUser.getId() : null;
        return recordMapper.findAll(patientId, medicalId, familyUserId, startDate, endDate);
    }

    @Override
    @Transactional
    public void createFromPlan(FollowupRecord record, Long planId, SysUser currentUser) {
        FollowupPlan plan = planService.findAccessible(planId, currentUser);
        if (plan == null || !"MEDICAL".equals(currentUser.getRole())) {
            throw new IllegalArgumentException("无权填写该随访记录");
        }
        if (!"PENDING".equals(plan.getStatus())) {
            throw new IllegalArgumentException("只有待随访计划可以填写记录");
        }
        if (recordMapper.findByPlanId(planId) != null) {
            throw new IllegalArgumentException("该计划已经填写过随访记录");
        }
        record.setPlanId(planId);
        record.setPatientId(plan.getPatientId());
        record.setMedicalId(currentUser.getId());
        if (record.getFollowupDate() == null) {
            record.setFollowupDate(LocalDate.now());
        }
        recordMapper.insert(record);
        planMapper.updateStatus(planId, "COMPLETED");
    }

    @Override
    public int countByPatient(Long patientId) {
        return recordMapper.countByPatient(patientId);
    }
}
