package com.example.mental.service;

import com.example.mental.entity.FollowupRecord;
import com.example.mental.entity.SysUser;

import java.time.LocalDate;
import java.util.List;

public interface FollowupRecordService {
    FollowupRecord findByPlanId(Long planId);

    List<FollowupRecord> list(Long patientId, LocalDate startDate, LocalDate endDate, SysUser currentUser);

    void createFromPlan(FollowupRecord record, Long planId, SysUser currentUser);

    int countByPatient(Long patientId);
}
